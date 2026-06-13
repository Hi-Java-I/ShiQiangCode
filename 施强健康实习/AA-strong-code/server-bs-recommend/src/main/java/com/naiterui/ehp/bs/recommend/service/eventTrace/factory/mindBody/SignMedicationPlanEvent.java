package com.naiterui.ehp.bs.recommend.service.eventTrace.factory.mindBody;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

public class SignMedicationPlanEvent implements BaseEvent {


    @Override
    public String getCode() {
        return EventTraceConstant.MIND_BODY_SIGN_MEDICATION_PLAN;
    }

    @Override
    public String getName() {
        return null;
    }
}
