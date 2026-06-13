package com.naiterui.ehp.bs.recommend.service.eventTrace.prescriptionActionFactory;

import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;

public class PrescriptionActionEvent implements BaseEvent {


    @Override
    public String getCode() {
        return EventCategoryEnum.PRESCRIPTION_ACTION.getCategory();
    }

    @Override
    public String getName() {
        return null;
    }
}
