package com.naiterui.ehp.bs.patient.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import lombok.Data;

/**
 * @ClassName ScanBindingDoctorEvent
 * @Description
 * @Author xuchenkang
 * @Date 2025/5/13 10:52
 */
@Data
public class ScanBindingDoctorEvent implements BaseEvent {
    @Override
    public String getCode() {
        return EventTraceConstant.CLIMACTERIC_BIND_DOCTOR;
    }

    @Override
    public String getName() {
        return null;
    }
}
