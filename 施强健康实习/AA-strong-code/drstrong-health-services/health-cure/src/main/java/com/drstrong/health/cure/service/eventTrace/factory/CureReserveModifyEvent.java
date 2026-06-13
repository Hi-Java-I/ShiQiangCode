package com.drstrong.health.cure.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

public class CureReserveModifyEvent implements BaseEvent {


    @Override
    public String getCode() {
        return EventTraceConstant.CURE_RESERVE_TRACE_TYPE_MODIFY;
    }

    @Override
    public String getName() {
        return null;
    }
}
