package com.drstrong.health.assistant.model.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @author xck
 * @description HospitalFollowTraceEvent
 * @since 2024/12/12
 */
public class HospitalFollowTraceEvent implements BaseEvent {

    @Override
    public String getCode() {
        return EventTraceConstant.HOSPITAL_FOLLOWUP_WORK_ORDER_TRACE;
    }

    @Override
    public String getName() {
        return null;
    }
}
