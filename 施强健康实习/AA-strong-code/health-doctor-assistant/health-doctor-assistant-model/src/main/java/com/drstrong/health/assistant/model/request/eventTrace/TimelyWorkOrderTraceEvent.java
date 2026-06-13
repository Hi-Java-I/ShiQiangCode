package com.drstrong.health.assistant.model.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

public class TimelyWorkOrderTraceEvent implements BaseEvent {
    @Override
    public String getCode() {
        return EventTraceConstant.TIMELY_WORK_ORDER_TRACE;
    }

    @Override
    public String getName() {
        return "";
    }
}
