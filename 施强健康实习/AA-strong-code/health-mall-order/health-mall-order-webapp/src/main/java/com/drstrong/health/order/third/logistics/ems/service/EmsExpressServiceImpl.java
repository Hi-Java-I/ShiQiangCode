package com.drstrong.health.order.third.logistics.ems.service;

import cn.hutool.core.util.CharsetUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.model.bo.LogisticsTraceLogBO;
import com.drstrong.health.order.service.logistics.ILogisticsTraceService;
import com.drstrong.health.order.third.logistics.ems.enums.DeliveryCodeEnum;
import com.drstrong.health.order.third.logistics.shunfeng.util.HttpClientUtil;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 邮政快递
 */
@Slf4j
@Service("chineseMedicineYouzheng")
public class EmsExpressServiceImpl implements ILogisticsTraceService {

    /**
     * 邮政秘钥
     */
    private static final String APP_KEY = "EC65E6831CDE7DB5";

    private static final String SERVER_URL = "http://211.156.195.35/querypush-twswn/mailTrack/queryMailTrackWn/plus";

    /**
     * 查询物流轨迹，有一些需要通过供应商进行区分，所以需要传入供应商类型
     *
     * @param deliveryId
     * @param phone
     * @param supplierCode
     * @author liuqiuyi
     * @date 2024/3/28 20:10
     */
    @Override
    public LogisticsInfoBO getTrace(String deliveryId, String phone, String supplierCode) {
        return getTrace(deliveryId, phone);
    }

    @Override
    public LogisticsInfoBO getTrace(String deliveryId, String phone) {
        String result = getTraceByEms(deliveryId);
        JSONObject resultJ = JSON.parseObject(result);
        if (Objects.isNull(resultJ)) {
            return null;
        }
        JSONArray responseItems = resultJ.getJSONArray("responseItems");
        if (CollectionUtils.isEmpty(responseItems)) {
            return null;
        }

        LogisticsInfoBO logisticsInfoBO = new LogisticsInfoBO();
        logisticsInfoBO.setDeliveryId(deliveryId);

        List<LogisticsTraceLogBO> traceList = responseItems.stream().map(route -> {
            JSONObject routeJ = (JSONObject) route;
            return new LogisticsTraceLogBO().setTime(routeJ.getDate("opTime"))
                    .setAddress(routeJ.getString("opOrgProvName") + routeJ.getString("opOrgCity"))
                    .setCode(routeJ.getString("opCode"))
                    .setContent(routeJ.getString("opDesc"));
        }).collect(Collectors.toList());
        logisticsInfoBO.setTraceLogs(traceList);

        setLogisticsStatus(logisticsInfoBO, traceList);

        return logisticsInfoBO;
    }

    private void setLogisticsStatus(LogisticsInfoBO logisticsInfoBO, List<LogisticsTraceLogBO> traceList) {
        LogisticsTraceLogBO lastLogisticsTraceLog = traceList.stream().max(Comparator.comparing(LogisticsTraceLogBO::getTime)).orElseThrow(RuntimeException::new);
        String deliveryCode = lastLogisticsTraceLog.getCode();
        if (DeliveryCodeEnum.PICKUP.getCode().equals(deliveryCode)) {
            logisticsInfoBO.setStatus(LogisticsStatusEnum.PICKUP.getCode());
        } else if (DeliveryCodeEnum.RECEIVED.getCode().equals(deliveryCode)) {
            logisticsInfoBO.setStatus(LogisticsStatusEnum.RECEIVED.getCode());
        } else {
            logisticsInfoBO.setStatus(LogisticsStatusEnum.ON_WAY.getCode());
        }
    }

    private String getTraceByEms(String deliveryId) {
        try {
            String msgBody = "{\"traceNo\":\"" + deliveryId + "\"}";
            String msgBodyEncode = URLEncoder.encode(msgBody, CharsetUtil.CHARSET_UTF_8.name());
            final Base64.Encoder encoder = Base64.getEncoder();
            String dataDigest = DigestUtils.md5DigestAsHex((msgBody + APP_KEY).getBytes());
            String dataDigestEncode = encoder.encodeToString(dataDigest.getBytes(CharsetUtil.CHARSET_UTF_8.name()));

            Map<String, String> paramMap = Maps.newHashMap();
            paramMap.put("sendID", "SQYY");
            paramMap.put("proviceNo", "99");
            paramMap.put("msgKind", "SQYY_JDPT_TRACE");
            paramMap.put("serialNo", RandomStringUtils.random(11));
            paramMap.put("sendDate", DateUtils.dateToStr(LocalDateTime.now()));
            paramMap.put("receiveID", "JDPT");
            paramMap.put("dataType", "1");
            paramMap.put("batchNo", "999");
            paramMap.put("dataDigest", dataDigestEncode);
            paramMap.put("msgBody", msgBodyEncode);

            return HttpClientUtil.post(SERVER_URL, paramMap);
        } catch (Exception e) {
            log.error("EmsExpressService getTrace出现异常", e);
        }

        return null;
    }

}
