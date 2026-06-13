package com.drstrong.health.common.dto.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;

@Data
@Accessors(chain = true)
@ApiModel("健管端就诊人列表")
public class PatientProfileListDaDTO {

    @ApiModelProperty("患者账号ID")
    @NotNull(message = "患者账号ID不能为空")
    private Long ucPatientId;

    @ApiModelProperty("医生账号ID")
    @NotNull(message = "医生账号ID不能为空")
    private Long ucDoctorId;

}