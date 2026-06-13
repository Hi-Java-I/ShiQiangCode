package com.drstrong.health.third.party.supplier.zb.util;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.JacksonMapper;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.model.supplier.zb.dto.SaveZbRequestDTO;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.supplier.zb.constants.ZbConstant;
import com.drstrong.health.third.party.supplier.zb.dto.request.ZbRequest;
import com.drstrong.health.third.party.supplier.zb.dto.response.ZbResult;
import com.drstrong.health.third.party.supplier.zb.feign.plus.B2cDepositRemotePlus;
import com.drstrong.health.third.party.supplier.zb.properties.ZbProperties;
import com.drstrong.health.third.party.tax.linlong.properties.CommonProperties;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/12 10:14
 */

@Slf4j
@Component
@EnableRetry
public class ZbRequestUtils {

    @Resource
    private ZbProperties zbProperties;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private CommonProperties commonProperties;

    @Resource
    private B2cDepositRemotePlus b2cDepositRemotePlus;

    /**
     * 默认1秒重试一次，最大重试3次
     *
     * @param zbRequest
     * @param <T>
     * @return
     */
    @Retryable(value = BusinessException.class)
    public <T> ZbResult<T> execute(ZbRequest zbRequest, Class<T> claszz) {
        Map<String, Object> executeParams = new TreeMap<>();
        HttpRequest request = null;
        if (Lists.newArrayList(ZbConstant.send_third_order, ZbConstant.send_third_postSale_order).contains(zbRequest.getBusinessType().intValue())) {
            request = buildThirdHttpRequest(zbRequest, executeParams);
        } else {
            request = buildHttpRequest(zbRequest, executeParams);
        }
        log.info("[远程调用中宝]url:{}, param:{}", zbRequest.getUrl(), CharSequenceUtil.maxLength(JSON.toJSONString(executeParams), 3000));
        HttpResponse response = request.execute();
        String result = response.body();
        log.info("[远程调用中宝]url:{}, result:{}", zbRequest.getUrl(), result);
        // 保存信息
        b2cDepositRemotePlus.saveDepositReqInfo(buildSaveZbRequestDTO(zbRequest, response));
        ZbResult<T> zbResult;
        try {
            zbResult = JSON.parseObject(result, new TypeReference<ZbResult<T>>() {
            });
            if (Lists.newArrayList(ZbConstant.send_third_order, ZbConstant.send_third_postSale_order).contains(zbRequest.getBusinessType()) && Objects.equals(ZbResult.SUCCESS_RETCODE, zbResult.getRetcode())) {
                zbResult.setResult(ZbResult.SUCCESS_CODE);
            }
            if (null != claszz) {
                zbResult.setClaszz(claszz);
            }
        } catch (Exception e) {
            log.error("[远程调用中宝失败]未知异常 url:{}, result:{}", zbRequest.getUrl(), result, e);
            throw new BusinessException(result);
        }

        if (null != zbResult && zbResult.isSuccess()) {
            return zbResult;
        } else {
            log.error("[远程调用中宝失败]url:{}, result:{}", zbRequest.getUrl(), result);
            if (Boolean.TRUE.equals(commonProperties.getAlarmDebug())) {
                recover(new BusinessException(result), zbRequest);
            }
            return zbResult;
        }
    }

    private SaveZbRequestDTO buildSaveZbRequestDTO(ZbRequest zbRequest, HttpResponse response) {
        SaveZbRequestDTO saveZbRequestDTO = new SaveZbRequestDTO();
        try {
            saveZbRequestDTO.setParams(zbRequest.getParams());
            saveZbRequestDTO.setZbType(zbRequest.getZbType());
            saveZbRequestDTO.setResponse(response.body());
            saveZbRequestDTO.setHttpStatus(response.getStatus());
            saveZbRequestDTO.setBusinessSn(getBusinessSn(zbRequest.getParams()));
            saveZbRequestDTO.setBusinessType(zbRequest.getBusinessType());
        } catch (Exception e) {
            log.warn("构造存储中宝请求参数对象异常", e);
        }
        return saveZbRequestDTO;
    }

    private String getBusinessSn(Map<String, Object> params) {
        try {
            if (null != params.get("order_id")) {
                return String.valueOf(params.get("order_id"));
            } else if (null != params.get("ids")) {
                return String.valueOf(params.get("ids"));
            } else if (null != params.get("order")) {
                Object order = params.get("order");
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(order));
                return jsonObject.getString("id");
            } else if (null != params.get("medicine_ids")) {
                return String.valueOf(params.get("medicine_ids"));
            }
        } catch (Exception e) {
            log.warn("获取businessType异常");
        }
        return CharSequenceUtil.EMPTY;
    }

    private HttpRequest buildHttpRequest(ZbRequest zbRequest, Map<String, Object> executeParams) {
        HttpRequest request = HttpRequest.post(zbRequest.getUrl());
        request.setReadTimeout(zbProperties.getReadTimeout());
        if (MapUtil.isNotEmpty(zbRequest.getParams())) {
            Map<String, Object> params = zbRequest.getParams();
            executeParams.putAll(params);
            String paramStr = URLUtil.buildQuery(convertToJsonValue(params), StandardCharsets.UTF_8);
            executeParams.put("sign", MD5.create().digestHex(String.format("%s&%s&%s", zbRequest.getAccessKey(), paramStr, zbRequest.getAccessKey())));
        }
        request = request.body(JSON.toJSONString(executeParams, SerializerFeature.DisableCircularReferenceDetect));
        return request;
    }

    private HttpRequest buildThirdHttpRequest(ZbRequest zbRequest, Map<String, Object> executeParams) {
        Long timestamp = System.currentTimeMillis() / 1000;
        StringBuilder sign = new StringBuilder().append("yzid").append(zbProperties.getGspYzid()).append("intertype").append(zbRequest.getInterType()).append("timestamp").append(timestamp).append("secret").append(zbProperties.getGspSecret());
        String url = String.format("%s?yzid=%s&intertype=%s&timestamp=%s&sign=%s", zbRequest.getThirdUrl(), zbProperties.getGspYzid(), zbRequest.getInterType(), timestamp, MD5.create().digestHex(sign.toString()).toUpperCase());
        HttpRequest request = HttpRequest.post(url);
        request.setReadTimeout(zbProperties.getReadTimeout());
        if (MapUtil.isNotEmpty(zbRequest.getParams())) {
            Map<String, Object> params = zbRequest.getParams();
            executeParams.putAll(params);
        }
        request = request.body(JSON.toJSONString(executeParams, SerializerFeature.DisableCircularReferenceDetect));
        log.info("buildThirdHttpRequest zbProperties:{},request:{}", JSON.toJSONString(zbProperties), JSON.toJSONString(request));
        return request;
    }

    /**
     * 远程调用中宝，失败之后报错
     *
     * @param businessException
     * @param zbRequest
     * @param <T>
     * @return
     */
    @Recover
    public <T> ZbResult<T> recover(BusinessException businessException, ZbRequest zbRequest) {
        systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.ZB.getValue(), zbRequest.getUrl(), JSON.toJSONString(zbRequest.getParams()), businessException.getMessage());
        return null;
    }

    private Map<String, String> convertToJsonValue(Map<String, Object> params) {
        Map<String, String> result = Maps.newHashMap();
        if (MapUtil.isEmpty(params)) {
            return result;
        }

        params.keySet().forEach(key -> {
            try {
                result.put(key, JacksonMapper.toJson(params.get(key)));
            } catch (IOException e) {
                log.error("转换中宝请求参数错误", e);
            }
        });

        return result;
    }
}
