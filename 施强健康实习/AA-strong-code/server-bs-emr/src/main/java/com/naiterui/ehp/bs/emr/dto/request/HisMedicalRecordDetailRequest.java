package com.naiterui.ehp.bs.emr.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class HisMedicalRecordDetailRequest {
    @ApiModelProperty(value = "患者PID")
    @NotBlank(message = "pid不能为空")
    private String pid;

    @ApiModelProperty(value = "门诊病历号")
    @NotBlank(message = "medicalRecordId不能为空")
    private String medicalRecordId;

    @ApiModelProperty(value = "对接类型")
    @NotNull(message = "type不能为空")
    private Integer operateType;

    @ApiModelProperty(value = "医院ID")
    @NotNull(message = "type不能为空")
    private Long hospitalId;

    @ApiModelProperty(value = "uc患者ID")
    private Long ucPatientId;

}
