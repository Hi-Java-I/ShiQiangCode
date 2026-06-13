package com.naiterui.ehp.bs.recommend.service.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class PrescriptionEventRecordProperties {

    @Value("${recommend.prescription.event.record.switch:true}")
    private Boolean recommendPrescriptionEventRecord;

}
