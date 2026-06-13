package com.drstrong.health.order.third.logistics.shunfeng.service;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.model.bo.LogisticsTraceLogBO;
import com.drstrong.health.order.third.logistics.shunfeng.model.*;
import com.drstrong.health.order.third.logistics.shunfeng.util.CallExpressServiceTools;
import com.naiterui.ehp.bp.utils.beans.XmlMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc TODO
 * @createTime 2022/08/22 17:42
 * @since TODO
 */
@Slf4j
@Component
public class SfCommonExpressHandle {

    private final CallExpressServiceTools client = CallExpressServiceTools.getInstance();
    
    public LogisticsInfoBO getTrace(SfTraceParam sfTraceParam) {
        SfTraceQueryRequest sfTraceQueryRequest = new SfTraceQueryRequest();
        sfTraceQueryRequest.setTrackingNumber(Arrays.asList(sfTraceParam.getDeliveryId()));
        sfTraceQueryRequest.setPhone(sfTraceParam.getPhone());
        SfTraceQueryResponse traceQueryResponse = this.getTraceBySf(sfTraceParam,sfTraceQueryRequest,new ParameterizedTypeReference<SfTraceQueryResponse>() {});
        if(Objects.isNull(traceQueryResponse) || CollectionUtil.isEmpty(traceQueryResponse.getSfRoutes())){
           return null;
        }
        SfRoute sfRoute = traceQueryResponse.getSfRoutes().get(0);

        LogisticsInfoBO logisticsInfo = new LogisticsInfoBO();
        logisticsInfo.setDeliveryId(sfTraceParam.getDeliveryId());
        List<SfRouteLogs> routeLogsList = sfRoute.getRouteLogsList();
        if (CollectionUtil.isEmpty(routeLogsList)) {
            logisticsInfo.setStatus(LogisticsStatusEnum.NONE.getCode());
            logisticsInfo.setTraceLogs(Collections.emptyList());
        } else {
            List<LogisticsTraceLogBO> traceList = routeLogsList.stream().map(route -> new LogisticsTraceLogBO().setTime(route.getAcceptTime())
                    .setAddress(route.getAcceptAddress())
                    .setCode(route.getOpcode())
                    .setContent(route.getRemark())).collect(Collectors.toList());
            logisticsInfo.setTraceLogs(traceList);
            setLogisticsStatus(logisticsInfo,traceList);

        }
        return logisticsInfo;
    }

    private void setLogisticsStatus(LogisticsInfoBO logisticsInfo, List<LogisticsTraceLogBO> traceList) {
        Optional<LogisticsTraceLogBO> first = traceList.stream().filter(t -> "80".equals(t.getCode())).findFirst();
        if (first.isPresent()) {
            logisticsInfo.setStatus(LogisticsStatusEnum.RECEIVED.getCode());
        } else {
            logisticsInfo.setStatus(LogisticsStatusEnum.ON_WAY.getCode());
        }
    }


    private SfTraceQueryResponse getTraceBySf(SfTraceParam sfTraceParam, SfTraceQueryRequest sfTraceQueryRequest, ParameterizedTypeReference<SfTraceQueryResponse> sfTraceQueryResponseParameterizedTypeReference) {
        try {
            sfTraceQueryRequest.setCode(sfTraceParam.getCODE());
            String resonceXml = CallExpressServiceTools.callSfExpressServiceByCSIM(sfTraceParam.getREQUEST_URL(), sfTraceQueryRequest.getXml(), sfTraceParam.getCODE(), sfTraceParam.getCHECK_WORD());
            return XmlMapper.fromXml(resonceXml, sfTraceQueryResponseParameterizedTypeReference);
        } catch (Exception e){
            log.error("SfCommonExpressHandle getTrace出现异常", e);
        }
        return null;
    }

}
