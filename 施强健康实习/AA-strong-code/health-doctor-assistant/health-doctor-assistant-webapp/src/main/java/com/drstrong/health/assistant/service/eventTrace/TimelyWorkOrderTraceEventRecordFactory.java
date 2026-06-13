package com.drstrong.health.assistant.service.eventTrace;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.model.request.TimelyWorkOrderTraceEventReq;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.TimelyWorkOrderEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.Collections;
import java.util.List;

@Slf4j
@Configurable
public class TimelyWorkOrderTraceEventRecordFactory implements BusinessEventRecordFactory {

    private TimelyWorkOrderTraceEventReq timelyWorkOrderTraceEventReq;

    public TimelyWorkOrderTraceEventRecordFactory(TimelyWorkOrderTraceEventReq timelyWorkOrderTraceEventReq) {
        this.timelyWorkOrderTraceEventReq = timelyWorkOrderTraceEventReq;
    }
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {

        List<BusinessEventRecordAddRequest> businessEventRecordAddRequestList = Lists.newArrayList();
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        TimelyWorkOrderEventContent timelyWorkOrderEventContent = BeanUtil.copyProperties(timelyWorkOrderTraceEventReq, TimelyWorkOrderEventContent.class);
        request.setBusinessId(timelyWorkOrderTraceEventReq.getWorkOrderId().toString())
                .setEventCategory(EventCategoryEnum.TIMELY_WORK_ORDER_ON.getCategory())
                .setBusinessType(timelyWorkOrderTraceEventReq.getBusinessType())
                .setEventType(timelyWorkOrderTraceEventReq.getEventType())
                .setEventContent(JSON.toJSONString(timelyWorkOrderEventContent))
                .setEventReason(EventTraceConstant.TIMELY_WORK_ORDER_TRACE_REASON)
                .setEventUser(timelyWorkOrderTraceEventReq.getAcceptUcUserId())
                .setEventUserType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                .setEventTime(LocalDateTimeUtil.now())
                .setRemarks(StrUtil.EMPTY);
        businessEventRecordAddRequestList.add(request);
        return businessEventRecordAddRequestList;
    }
}
