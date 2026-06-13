package com.naiterui.ehp.bs.emr.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import lombok.Data;

/**
 * @ClassName SupplementMedicalRecordFactory
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/17 16:12
 */
@Data
public class SupplementMedicalEvent implements BaseEvent {
    @Override
    public String getCode() {
        return EventTraceConstant.MIND_BODY_SUPPLEMENT_MEDICAL;
    }

    @Override
    public String getName() {
        return null;
    }
}
