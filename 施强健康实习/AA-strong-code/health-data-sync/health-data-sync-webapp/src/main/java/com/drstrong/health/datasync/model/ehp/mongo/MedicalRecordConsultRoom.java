package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

@Data
public class MedicalRecordConsultRoom extends BaseMedicalRecordConsultRoom {

    /**
     * 患者病历记录id
     */
    private String recordId;
    /**
     * 家庭成员id
     */
    private Long familyId;

    /**
     * 患者病历最完成时间
     */
    private Long finishTime;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
