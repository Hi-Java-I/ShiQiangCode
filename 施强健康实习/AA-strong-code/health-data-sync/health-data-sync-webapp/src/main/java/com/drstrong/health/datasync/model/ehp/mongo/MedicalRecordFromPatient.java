package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.Date;

@Data
public class MedicalRecordFromPatient extends BaseMedicalRecordPatient implements Serializable {

    private static final long serialVersionUID = 694940451205906127L;
    /**
     * 患者病历id
     */
    private String patientCaseId;
    /**
     * 家庭成员id
     */
    private Long familyId;
    /**
     * 医院id：<code>hospitalId</code>
     */
    private Integer hospitalId;
    /**
     * 科室id：<code>departmentId</code>
     */
    private Integer departmentId;
    /**
     * 患者病历生成时间
     */
    private Date patientCreateDate;

    private String medicAllergysStr;

    private String pastDiseasesStr;

    private String familyDiseasesStr;

    private String hereditaryDiseasesStr;

    private String smokeStr;

    private String drinkStr;

    /**
     * 患者病历最完成时间
     */
    private Long finishTime;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
