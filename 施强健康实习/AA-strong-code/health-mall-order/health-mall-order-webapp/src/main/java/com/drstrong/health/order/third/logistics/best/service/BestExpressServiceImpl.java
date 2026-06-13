package com.drstrong.health.order.third.logistics.best.service;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.model.bo.LogisticsTraceLogBO;
import com.drstrong.health.order.service.logistics.ILogisticsTraceService;
import com.drstrong.health.order.third.logistics.best.model.BestMailNos;
import com.drstrong.health.order.third.logistics.best.model.BestTraceQueryRequest;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.net.RestHttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 百世快递
 */
@Slf4j
@Service("huitongkuaidi")
public class BestExpressServiceImpl implements ILogisticsTraceService {

    private static final String partnerId = "65441";

    private static final String partnerKey = "p5h7waktf8a4";

    private static final String serviceUrl = "http://edi-q9.ns.800best.com/kd/api/process";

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
        String result = getTraceByBest(deliveryId);
        JSONObject resultJ = JSON.parseObject(result);
        if (Objects.isNull(resultJ)) {
            return null;
        }
        JSONArray data = resultJ.getJSONArray("traceLogs");
        if (CollectionUtils.isEmpty(data)) {
            return null;
        }
        JSONObject routeRespJ = data.getJSONObject(0);
        LogisticsInfoBO logisticsInfo = new LogisticsInfoBO();
        logisticsInfo.setDeliveryId(deliveryId);
        JSONArray routesArr = routeRespJ.getJSONObject("traces").getJSONArray("trace");
        if (CollectionUtil.isEmpty(routesArr)) {
            logisticsInfo.setStatus(LogisticsStatusEnum.NONE.getCode());
            logisticsInfo.setTraceLogs(Collections.emptyList());
        } else {
            List<LogisticsTraceLogBO> traceList = routesArr.stream().map(route -> {
                JSONObject routeJ = (JSONObject) route;
                return new LogisticsTraceLogBO().setTime(routeJ.getDate("acceptTime"))
                        .setAddress(routeJ.getString("acceptAddress"))
                        .setCode(routeJ.getString("scanType"))
                        .setContent(routeJ.getString("remark"));
            }).collect(Collectors.toList());
            logisticsInfo.setTraceLogs(traceList);
            setLogisticsStatus(logisticsInfo,traceList);

        }
        return logisticsInfo;
    }

    private void setLogisticsStatus(LogisticsInfoBO logisticsInfo, List<LogisticsTraceLogBO> traceList) {
        List<String> collect = traceList.stream().map(LogisticsTraceLogBO::getCode).collect(Collectors.toList());
        if (collect.contains("签收") || collect.contains("用户提货") || collect.contains("代理点签收") || collect.contains("特殊签收")) {
            logisticsInfo.setStatus(LogisticsStatusEnum.RECEIVED.getCode());
        } else if (collect.contains("收件")) {
            logisticsInfo.setStatus(LogisticsStatusEnum.PICKUP.getCode());
        } else if (collect.contains("拒收")) {
            logisticsInfo.setStatus(LogisticsStatusEnum.REJECT.getCode());
        } else {
            logisticsInfo.setStatus(LogisticsStatusEnum.ON_WAY.getCode());
        }
    }

    private String getTraceByBest(String deliveryId) {
        BestTraceQueryRequest traceQueryRequest = new BestTraceQueryRequest();
        BestMailNos mailNos = new BestMailNos();
        mailNos.setMailNo(Arrays.asList(deliveryId));
        traceQueryRequest.setMailNos(mailNos);
        try{
            String bizData = JacksonMapper.toJson(traceQueryRequest);
            Map<String, String> params = Maps.newHashMap();
            params.put("serviceType", traceQueryRequest.getServiceType());
            params.put("bizData", bizData);
            params.put("partnerID", partnerId);
            params.put("sign", MD5.md5(bizData + partnerKey));
            ResponseEntity<String> responseEntity = RestHttpUtil.post()
                    .url(serviceUrl)
                    .paramMap(params)
                    .execute(new ParameterizedTypeReference<String>() {
                    });
            return responseEntity.getBody();
        } catch (Exception e){
            log.error("BestExpressServiceImpl getTrace出现异常", e);
        }
        return null;
    }
}
