package com.drstrong.health.cure.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import lombok.Data;

@Data
public class CureReserveActionRecordEvent implements BaseEvent {

    @Override
    public String getCode() {
        return EventTraceConstant.CURE_RESERVE_TRACE_TYPE_ACTION_RECORD;
    }

    @Override
    public String getName() {
        return null;
    }

}
