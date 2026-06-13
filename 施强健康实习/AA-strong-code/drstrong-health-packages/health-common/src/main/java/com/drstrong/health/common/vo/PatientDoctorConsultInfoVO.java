package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PatientDoctorConsultInfoVO {
    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 是否正在问诊
     */
    private Boolean consulting;

    /**
     * 收费金额（单位分）
     */
    private Integer charge;

    @ApiModelProperty("图文咨询配置id")
    private Long consultFeeConfigId;
}
