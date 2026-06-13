package com.drstrong.health.common.dto.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationTimeChangeDTO {

    @ApiModelProperty(value = "变更前时间")
    private String beforeChangeTime;

    @ApiModelProperty(value = "变更后时间")
    private String afterChangeTime;

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "操作人ucId")
    private Long operatorUcId;

    @ApiModelProperty(value = "操作人角色")
    private Integer operatorRole;

}
