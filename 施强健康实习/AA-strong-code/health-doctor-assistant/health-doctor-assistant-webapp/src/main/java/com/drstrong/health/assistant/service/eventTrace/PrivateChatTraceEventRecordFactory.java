package com.drstrong.health.assistant.service.eventtrace;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.model.request.PrivateChatTraceEventReq;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * @ClassName PrivateChatTraceEventRecordFactory
 * @Description
 * @Author xuchenkang
 * @Date 2024/12/12 11:58
 */
public class PrivateChatTraceEventRecordFactory implements BusinessEventRecordFactory {
    private PrivateChatTraceEventReq privateChatTraceEventReq;

    public PrivateChatTraceEventRecordFactory(PrivateChatTraceEventReq privateChatTraceEventReq) {
        this.privateChatTraceEventReq = privateChatTraceEventReq;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequestList = Lists.newArrayList();
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setBusinessId(privateChatTraceEventReq.getBussinessId())
                .setEventCategory(EventCategoryEnum.WORK_ORDER.getCategory())
                .setBusinessType(privateChatTraceEventReq.getBussinessType())
                .setEventType(privateChatTraceEventReq.getBussinessType())
                .setEventContent(JSON.toJSONString(privateChatTraceEventReq.getRequireFollowHitSceneDTOS()))
                .setEventReason(EventTraceConstant.PRIVATE_CHAT_TRACE_REASON)
                .setEventUser(privateChatTraceEventReq.getUcPatientId())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventTime(LocalDateTimeUtil.now())
                .setRemarks(StrUtil.EMPTY);
        businessEventRecordAddRequestList.add(request);
        return businessEventRecordAddRequestList;
    }
}
