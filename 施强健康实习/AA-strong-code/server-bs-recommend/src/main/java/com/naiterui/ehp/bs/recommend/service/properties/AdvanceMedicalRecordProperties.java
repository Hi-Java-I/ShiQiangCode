package com.naiterui.ehp.bs.recommend.service.properties;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
@Slf4j
public class AdvanceMedicalRecordProperties {

    @Value("${file.pre.fix}")
    private String prefixUrl;

    @Value("${prescription.card.content:已为患者安排下次复诊，患者确认后将提供「全病程服务」}")
    private String prescriptionCardContent;

    @Value("${advance.medical.record.prescription.card.content:已为患者安排下次复诊，并将为患者提供「全病程服务」}")
    private String advanceMedicalRecordCardContent;

    @Value("${doctor.asign.delay.seconds:5}")
    private Long doctorAsignDelaySeconds;

    @Value("${pharmacist.asign.delay.seconds:12}")
    private Long pharmacistAsignDelaySeconds;

    /**
     * 处方签名数据处理时间(处方创建超过多少小时不处理)
     */
    @Value("${recommend.asign.handle.hour:5}")
    private Integer recommendAsignHandleHour;

}
