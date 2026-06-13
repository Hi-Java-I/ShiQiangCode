package com.drstrong.health.cure.service.eventTrace.factory;

import java.time.LocalDateTime;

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
import java.util.*;

/**
 * @ClassName ConfirmConsultTraceEventRecordFactory
 * @Description
 * @Author zhangzhenwu
 * @Date 2025/11/25
 */
@Slf4j
@Component
public class ConfirmConsultTraceEventRecordFactory implements BusinessEventRecordFactory {

    @Resource
    EventTraceSDK eventTraceSdk;

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        ConfirmConsultTraceEvent confirmConsultTraceEvent = (ConfirmConsultTraceEvent) baseEvent;
        // 组装数据
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.CONSULT.getCategory())
                .setBusinessId(String.valueOf(confirmConsultTraceEvent.getConsultId()))
                .setCorrelationId(String.valueOf(confirmConsultTraceEvent.getConsultId()))
                .setBusinessType(EventCategoryEnum.CONSULT.getCategory())
                .setEventType(EventTraceConstant.CONFIRM_CONSULT_RESERVATION)
                .setEventReason(EventTraceConstant.CONFIRM_CONSULT_RESERVATION_REASON)
                .setEventContent(JSONUtil.toJsonStr(confirmConsultTraceEvent.getContent()))
                .setEventUser(confirmConsultTraceEvent.getConfirmUcId())
                .setEventUserType(confirmConsultTraceEvent.getConfirmRole())
                .setEventTime(LocalDateTime.now());
        ArrayList<BusinessEventRecordAddRequest> businessEventRecordAddRequestArrayList = Lists.newArrayList(request);
        log.info("电话咨询确认，写入埋点中心的参数为：{}", JSONUtil.toJsonStr(businessEventRecordAddRequestArrayList));
        return businessEventRecordAddRequestArrayList;
    }

    public void sendEvent(ConfirmConsultTraceEvent confirmConsultTraceEvent) {
        try {
            eventTraceSdk.preSaveBusinessEventRecord(confirmConsultTraceEvent, this);
        } catch (Exception e) {
            log.error("确认电话咨询预约埋点失败", e);
        }
    }
}
