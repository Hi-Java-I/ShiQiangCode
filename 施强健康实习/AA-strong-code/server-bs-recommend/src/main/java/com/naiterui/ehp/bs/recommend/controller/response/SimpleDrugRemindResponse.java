package com.naiterui.ehp.bs.recommend.controller.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class SimpleDrugRemindResponse {
    @ApiModelProperty(value = "id")
    private String id;
    @ApiModelProperty(value = "处方ID")
    private Long recomId;
    @ApiModelProperty(value = "医生ID")
    private Long ucDoctorId;
    @ApiModelProperty(value = "患者ID")
    private Long ucPatientId;
    @ApiModelProperty(value = "过期时间")
    private Date dueAt;
}
