package com.drstrong.health.order.third.logistics.zto.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.model.bo.LogisticsTraceLogBO;
import com.drstrong.health.order.service.logistics.ILogisticsTraceService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.net.RestHttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 中通快递
 */
@Slf4j
@Service("zhongtong")
public class ZtoExpressServiceImpl implements ILogisticsTraceService {

    private static final String companyId = "e06acc95e4b449b58021d57c49cea8d9";

    private static final String companyKey = "e8fa246b92f3";

    private static final String serviceUrl = "http://japi.zto.cn/traceInterfaceNewTraces";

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
        String result = getTraceByZto2(deliveryId);
        JSONObject resultJ = JSON.parseObject(result);
        if (Objects.isNull(resultJ)) {
            return null;
        }
        JSONArray data = resultJ.getJSONArray("data");
        if (CollectionUtils.isEmpty(data)) {
            return null;
        }
        JSONObject routeRespJ = data.getJSONObject(0);
        LogisticsInfoBO logisticsInfo = new LogisticsInfoBO();
        logisticsInfo.setDeliveryId(deliveryId);
        JSONArray routesArr = routeRespJ.getJSONArray("traces");
        if (CollectionUtil.isEmpty(routesArr)) {
            logisticsInfo.setStatus(LogisticsStatusEnum.NONE.getCode());
            logisticsInfo.setTraceLogs(Collections.emptyList());
        } else {
            List<LogisticsTraceLogBO> traceList = routesArr.stream().map(route -> {
                JSONObject routeJ = (JSONObject) route;
                return new LogisticsTraceLogBO().setTime(routeJ.getDate("scanDate"))
                        .setAddress(routeJ.getString("scanSite"))
                        .setCode(routeJ.getString("scanType"))
                        .setContent(routeJ.getString("desc"));
            }).collect(Collectors.toList());
            logisticsInfo.setTraceLogs(traceList);
            setLogisticsStatus(logisticsInfo,traceList);

        }
        return logisticsInfo;
    }

    private void setLogisticsStatus(LogisticsInfoBO logisticsInfo, List<LogisticsTraceLogBO> traceList) {
        List<String> collect = traceList.stream().map(LogisticsTraceLogBO::getCode).collect(Collectors.toList());
        if (collect.contains("签收") || collect.contains("第三方签收") || collect.contains("ARRIVAL") || collect.contains("SIGNED")) {
            logisticsInfo.setStatus(LogisticsStatusEnum.RECEIVED.getCode());
        } else if (collect.contains("收件")) {
            logisticsInfo.setStatus(LogisticsStatusEnum.PICKUP.getCode());
        } else if (collect.contains("退件签收")) {
            logisticsInfo.setStatus(LogisticsStatusEnum.REJECT.getCode());
        } else {
            logisticsInfo.setStatus(LogisticsStatusEnum.ON_WAY.getCode());
        }
    }

    private String getTraceByZto(String deliveryId) {
        try{
            Map<String, String> paramMap = Maps.newHashMap();
            paramMap.put("data", JacksonMapper.toJson(deliveryId));
            paramMap.put("msg_type", "NEW_TRACES");
            paramMap.put("company_id", companyId);

            String strToDigestBuilder = paramMap.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue() + "&").collect(Collectors.joining());

            Map<String, String> header = Maps.newHashMap();
            header.put("x-companyid", companyId);
            String datadigest = Base64.encodeBase64String(DigestUtils.md5(strToDigestBuilder.substring(0, strToDigestBuilder.length() - 1) + companyKey));
            header.put("x-datadigest", datadigest);
            ResponseEntity<String> responseEntity = RestHttpUtil.post()
                    .url(serviceUrl)
                    .header(header)
                    .paramMap(paramMap)
                    .execute(new ParameterizedTypeReference<String>() {
                    });
            return responseEntity.getBody();

        } catch (Exception e){
            log.error("ZtoExpressServiceImpl getTrace出现异常", e);
        }
        return null;
    }

    private String getTraceByZto2(String deliveryId) {
        try{
            Map<String, String> paramMap = Maps.newHashMap();
            paramMap.put("data", JacksonMapper.toJson(deliveryId));
            paramMap.put("msg_type", "NEW_TRACES");
            paramMap.put("company_id", companyId);

            String strToDigestBuilder = paramMap.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue() + "&").collect(Collectors.joining());

            Map<String, List<String>> header = Maps.newHashMap();
            header.put("x-companyid", Lists.newArrayList(companyId));
            String datadigest = Base64.encodeBase64String(DigestUtils.md5(strToDigestBuilder.substring(0, strToDigestBuilder.length() - 1) + companyKey));
            header.put("x-datadigest", Lists.newArrayList(datadigest));
            HttpResponse execute = HttpRequest.post(serviceUrl).header(header).body(paramMap.toString()).timeout(10000).execute();
            return execute.body();
        } catch (Exception e){
            log.error("ZtoExpressServiceImpl getTrace出现异常", e);
        }
        return null;
    }
}
