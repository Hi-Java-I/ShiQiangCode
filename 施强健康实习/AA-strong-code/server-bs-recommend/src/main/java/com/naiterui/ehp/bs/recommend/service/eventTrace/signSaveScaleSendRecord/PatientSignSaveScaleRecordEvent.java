package com.naiterui.ehp.bs.recommend.service.eventTrace.signSaveScaleSendRecord;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;


/**
 * 签收保存记录
 * @author wuheng
 */
public class PatientSignSaveScaleRecordEvent implements BaseEvent {


    @Override
    public String getCode() {
        return EventTraceConstant.MIND_BODY_PATIENT_SAVE_SEND_SCALE_EVENT;
    }

    @Override
    public String getName() {
        return null;
    }
}
