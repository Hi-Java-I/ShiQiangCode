package com.drstrong.health.order.third.logistics.jd.service;

import com.drstrong.health.order.constants.enums.LogisticsStatusEnum;
import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.model.bo.LogisticsTraceLogBO;
import com.drstrong.health.order.service.logistics.ILogisticsTraceService;
import com.drstrong.health.ware.enums.SupplierNewEnum;
import com.jd.open.api.sdk.DefaultJdClient;
import com.jd.open.api.sdk.JdClient;
import com.jd.open.api.sdk.domain.etms.TraceDynamicQueryService.response.queryDynamicTraceInfo.TraceInfo;
import com.jd.open.api.sdk.domain.etms.TraceDynamicQueryService.response.queryDynamicTraceInfo.TraceQueryResponse;
import com.jd.open.api.sdk.request.etms.TraceDynamicQueryServiceQueryDynamicTraceInfoRequest;
import com.jd.open.api.sdk.response.etms.TraceDynamicQueryServiceQueryDynamicTraceInfoResponse;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 京东物流
 */
@RefreshScope
@Slf4j
@Service("jingdong")
public class JDLogisticsTraceServiceImpl implements ILogisticsTraceService {

    private static final String SERVER_URL = "https://api.jd.com/routerjson";

    private static final String JD_TIME_FORMAT = "yyyy/MM/dd HH:mm:ss";

    @Value("${logistics.jd.appKey}")
    private String appKey;

    @Value("${logistics.jd.appSecret}")
    private String appSecret;

    @Value("${logistics.jd.accessToken}")
    private String accessToken;

    @Value("${logistics.jd.customerCode}")
    private String customerCode;

    @Value("${logistics.jd.yt.customerCode}")
    private String ytCustomerCode;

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
        JdClient client = new DefaultJdClient(SERVER_URL, accessToken, appKey, appSecret);
        TraceDynamicQueryServiceQueryDynamicTraceInfoRequest request = new TraceDynamicQueryServiceQueryDynamicTraceInfoRequest();
        if (Objects.equals(SupplierNewEnum.YING_TE.getCode(), supplierCode)) {
            request.setCustomerCode(ytCustomerCode);
        } else {
            request.setCustomerCode(customerCode);
        }
        request.setWaybillCode(deliveryId);

        try {
            TraceDynamicQueryServiceQueryDynamicTraceInfoResponse traceInfoResponse = client.execute(request);
            TraceQueryResponse traceQueryResponse = traceInfoResponse.getResponse();
            List<TraceInfo> dataList = traceQueryResponse.getData();

            if (CollectionUtils.isNotEmpty(dataList)) {
                LogisticsInfoBO logisticsInfoBO = new LogisticsInfoBO();
                logisticsInfoBO.setDeliveryId(deliveryId);

                List<LogisticsTraceLogBO> traceList = dataList.stream()
                        .map(route -> new LogisticsTraceLogBO().setTime(DateUtil.parseStrToCustomPatternDate(route.getOpeTime(), JD_TIME_FORMAT))
                                .setContent(route.getOpeRemark())
                                .setCode(route.getState()))
                        .sorted(Comparator.comparing(LogisticsTraceLogBO::getTime).reversed())
                        .collect(Collectors.toList());
                logisticsInfoBO.setTraceLogs(traceList);

                setLogisticsStatus(logisticsInfoBO, traceList.get(0));
                return logisticsInfoBO;
            }
        } catch (Exception e) {
            log.error("JDLogisticsTraceServiceImpl获取京东物流轨迹异常, msg={}", e.getMessage(), e);
        }
        return null;
    }

    @Override
    public LogisticsInfoBO getTrace(String deliveryId, String phone) {
        return null;
    }

    private void setLogisticsStatus(LogisticsInfoBO logisticsInfoBO, LogisticsTraceLogBO lastLogisticsTraceLog) {
        String deliveryCode = lastLogisticsTraceLog.getCode();
        logisticsInfoBO.setStatus(getDeliveryStatusByState(deliveryCode));
    }

    // deliveryCode为最新的物流轨迹对应的快递状态码
    private static Integer getDeliveryStatusByState(String deliveryCode) {
        Integer deliveryStatus = LogisticsStatusEnum.ON_WAY.getCode(); // 默认运输中
        if (Objects.isNull(deliveryCode)) {
            return deliveryStatus;
        }

        switch (deliveryCode) {
            case "-625":
                deliveryStatus = LogisticsStatusEnum.PICKUP.getCode(); break; //  已揽收
            case "150":
                deliveryStatus = LogisticsStatusEnum.RECEIVED.getCode(); break; // 已签收
            case "160":
                deliveryStatus = LogisticsStatusEnum.REJECT.getCode(); break; // 拒收
            default: break;
        }
        return deliveryStatus;
    }

}
