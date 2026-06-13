package com.drstrong.health.third.party.wanliniu.util;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.crypto.digest.MD5;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.mq.SystemAlarmProducer;
import com.drstrong.health.third.party.supplier.zb.dto.response.ZbResult;
import com.drstrong.health.third.party.tax.linlong.properties.CommonProperties;
import com.drstrong.health.third.party.wanliniu.properties.WanLiNiuProperties;
import com.drstrong.health.third.party.wanliniu.response.WanLiNiuResult;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description WanLiNiuRequestUtils
 * @since 2025/7/7
 */
@Slf4j
@Component
@EnableRetry
public class WanLiNiuRequestUtils {

    @Resource
    private WanLiNiuProperties wanLiNiuProperties;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private CommonProperties commonProperties;

    @Retryable(value = BusinessException.class)
    public <T> WanLiNiuResult<T> execute(Map<String, Object> params, Class<T> claszz, String url) {
        params = buildExecuteParams(params);
        log.info("[远程调用万里牛]url:{},param:{}", url, CharSequenceUtil.maxLength(JSON.toJSONString(params), 3000));
        String result = HttpUtil.post(url, params);
        log.info("[远程调用万里牛]url:{},result:{}", url, result);
        WanLiNiuResult<T> wanLiNiuResult;
        try {
            wanLiNiuResult = JSON.parseObject(result, new TypeReference<WanLiNiuResult<T>>() {
            });
            if (null != claszz) {
                wanLiNiuResult.setClaszz(claszz);
            }
        } catch (Exception e) {
            log.error("[远程调用万里牛]未知异常 url:{}, result:{}", url, result, e);
            throw new BusinessException(result);
        }
        if (null != wanLiNiuResult && wanLiNiuResult.getCode().equals("0")) {
            return wanLiNiuResult;
        } else {
            log.error("[远程调用万里牛]url:{}, result:{}", url, result);
            if (Boolean.TRUE.equals(commonProperties.getAlarmDebug())) {
                recover(new BusinessException(result), params, url);
            }
            return wanLiNiuResult;
        }
    }

    private Map<String, Object> buildExecuteParams(Map<String, Object> executeParams) {
        executeParams.put("_app", wanLiNiuProperties.getAppKey());
        executeParams.put("_t", System.currentTimeMillis() / 1000);
        Map<String, Object> params = Maps.newLinkedHashMap();
        List<String> paramKeys = executeParams.keySet().stream().sorted().collect(Collectors.toList());
        paramKeys.forEach(s -> params.put(s, executeParams.get(s)));
        StringBuilder sign = new StringBuilder(wanLiNiuProperties.getSecret());
        if (MapUtil.isNotEmpty(executeParams)) {
            StringBuilder finalSign = sign;
            params.forEach((k, v) -> finalSign.append(URLEncoder.encode(k)).append("=").append(URLEncoder.encode(v.toString())).append("&"));
            sign = new StringBuilder(finalSign.substring(0, finalSign.length() - 1));
        }
        sign.append(wanLiNiuProperties.getSecret());
        params.put("_sign", MD5.create().digestHex(sign.toString()));
        return params;
    }

    /**
     * 远程调用万里牛,失败之后报错
     *
     * @param businessException
     * @param params
     * @param <T>
     * @return
     */
    @Recover
    public <T> ZbResult<T> recover(BusinessException businessException, Map<String, Object> params, String url) {
        systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.WAN_LI_NIU.getValue(), url, JSON.toJSONString(params), businessException.getMessage());
        return null;
    }
}
