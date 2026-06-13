package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @version 1.0
 * @title PatientDoctorGroupDTO
 * @description
 * @create 2024/7/15
 */
@Data
public class PatientDoctorGroupDTO {

    @ApiModelProperty(value = "医生id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者id")
    private Long ucPatientId;

    @ApiModelProperty(value = "私聊群id")
    private String assistantPatientGroupId;

}
