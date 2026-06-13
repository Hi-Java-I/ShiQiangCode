package com.drstrong.health.user.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 医生符合条件的医院信息
 */
@Data
public class DoctorHospitalVO {

    @ApiModelProperty(value = "医生ucUserId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生名字")
    private String doctorName;

    @ApiModelProperty(value = "医院id")
    private Long hospitalId;

}
