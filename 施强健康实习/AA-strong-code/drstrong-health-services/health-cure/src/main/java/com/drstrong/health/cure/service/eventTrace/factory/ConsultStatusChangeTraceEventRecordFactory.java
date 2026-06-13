package com.drstrong.health.cure.service.eventTrace.factory;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 问诊待确认->确认状态变更事件埋点
 *
 * @ClassName ConsultStatusChangeTraceEventRecordFactory
 * @Description
 * @Author zhangzhenwu
 * @Date 2025/11/25
 */
@Slf4j
@Component
public class ConsultStatusChangeTraceEventRecordFactory implements BusinessEventRecordFactory {

    @Resource
    EventTraceSDK eventTraceSdk;

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        ConsultStatusChangeTraceEvent event = (ConsultStatusChangeTraceEvent) baseEvent;
        // 组装数据
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.CONSULT.getCategory())
                .setBusinessId(String.valueOf(event.getConsultId()))
                .setCorrelationId(String.valueOf(event.getConsultId()))
                .setBusinessType(EventCategoryEnum.CONSULT.getCategory())
                .setEventType(EventTraceConstant.CONSULT_STATUS_CHANGE)
                .setEventReason(EventTraceConstant.CONSULT_STATUS_CHANGE_REASON)
                .setEventContent(JSONUtil.toJsonStr(event.getContent()))
                .setEventUser(event.getConfirmUcId())
                .setEventUserType(event.getConfirmRole())
                .setEventTime(LocalDateTime.now());
        ArrayList<BusinessEventRecordAddRequest> businessEventRecordAddRequestArrayList = Lists.newArrayList(request);
        log.info("问诊状态变更，写入埋点中心的参数为：{}", JSONUtil.toJsonStr(businessEventRecordAddRequestArrayList));
        return businessEventRecordAddRequestArrayList;
    }

    public void sendEvent(ConsultStatusChangeTraceEvent traceEvent) {
        try {
            eventTraceSdk.preSaveBusinessEventRecord(traceEvent, this);
        } catch (Exception e) {
            log.error("问诊状态变更埋点失败", e);
        }
    }
}
