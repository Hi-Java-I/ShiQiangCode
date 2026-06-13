package com.drstrong.health.common.dto.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
@ApiModel("患者就诊人列表")
public class PatientProfileListDTO {

    @ApiModelProperty("患者uc账号ID")
//    @NotNull(message = "患者账号ID不能为空")
    private Long ucPatientId;

    @ApiModelProperty("患者账号ID")
    private Long patientId;

}