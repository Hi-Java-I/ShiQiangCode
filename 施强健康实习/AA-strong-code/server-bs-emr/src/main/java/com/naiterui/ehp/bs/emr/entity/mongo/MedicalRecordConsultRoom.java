package com.naiterui.ehp.bs.emr.entity.mongo;

import org.apache.commons.lang3.builder.ToStringBuilder;

/**
 * 线上诊室病历
 *
 * @author lichaopi
 * @since 1.0.0
 */
public class MedicalRecordConsultRoom extends BaseMedicalRecordConsultRoom {

    private static final long serialVersionUID = 1568473289676898362L;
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

    public String getRecordId() {
        return this.recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public Long getFamilyId() {
        return this.familyId;
    }

    public void setFamilyId(Long familyId) {
        this.familyId = familyId;
    }

    public Long getFinishTime() {
        return this.finishTime;
    }

    public void setFinishTime(Long finishTime) {
        this.finishTime = finishTime;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
