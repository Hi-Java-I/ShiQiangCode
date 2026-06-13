package com.drstrong.health.assistant.model.request.eventTrace;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

/**
 * @author huangpeng
 * @description PatientGuideTraceEvent
 * @since 2024/12/11
 */
public class PatientGuideTraceEvent implements BaseEvent {

    @Override
    public String getCode() {
        return EventTraceConstant.PATIENT_GUIDE_TRACE;
    }

    @Override
    public String getName() {
        return null;
    }
}
