package com.drstrong.health.common.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PatientDiseaseListRequest {


    @ApiModelProperty(value = "患者用户中心Id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "创建时间-开始")
    private Date createAtFrom;

    @ApiModelProperty(value = "创建时间-结束")
    private Date createAtTo;
}
