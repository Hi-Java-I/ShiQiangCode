package com.drstrong.health.cure.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import lombok.Data;

@Data
public class AcceptConsultEvent implements BaseEvent {
    @Override
    public String getCode() {
        return EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT;
    }

    @Override
    public String getName() {
        return null;
    }
}
