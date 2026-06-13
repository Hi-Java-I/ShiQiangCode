package com.naiterui.ehp.bs.recommend.controller.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SimpleIdRequest {
    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;
    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;
}
