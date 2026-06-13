package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Mars
 * @description 业务用户ID VO类
 * @createDate 2021/9/2 19:47
 */
@Data
@ApiModel("业务用户id VO类")
public class OldUserIdVO {

    @ApiModelProperty("业务患者id")
    private Long patientId;

    @ApiModelProperty("业务医生id")
    private Long doctorId;

    @ApiModelProperty("用户中心患者id")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生id")
    private Long ucDoctorId;
}