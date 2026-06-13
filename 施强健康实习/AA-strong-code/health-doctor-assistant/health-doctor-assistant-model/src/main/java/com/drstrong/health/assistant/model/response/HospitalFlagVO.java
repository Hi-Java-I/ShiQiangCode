package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class HospitalFlagVO implements Serializable {

    private static final long serialVersionUID = -726211548371096551L;

    @ApiModelProperty("院内记录标识 true-显示 false-不显示")
    private Boolean insideHospitalFlag;

    @ApiModelProperty("随访计划展示页标识 true-随访计划 false-患者档案")
    private Boolean followUpOrderFlag;

    @ApiModelProperty("患者随访id")
    private Long patientPlanId;

    @ApiModelProperty("患者随访阶段id")
    private Long patientPlanDetailId;

    @ApiModelProperty("患者id")
    private Long ucPatientId;

    @ApiModelProperty("组织id")
    private Long orgId;

    @ApiModelProperty("随访计划ID")
    private Long followupPlanId;
}
