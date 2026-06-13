package com.naiterui.ehp.bs.recommend.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;

public class RecommendDoctorNewEvent implements BaseEvent {


    @Override
    public String getCode() {
        return EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW;
    }

    @Override
    public String getName() {
        return null;
    }
}
