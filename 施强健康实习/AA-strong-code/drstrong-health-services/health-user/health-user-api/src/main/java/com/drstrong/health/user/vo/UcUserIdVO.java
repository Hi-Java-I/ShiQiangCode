package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Mars
 * @description 用户中心用户ID VO类
 * @createDate 2021/9/2 19:47
 */
@Data
@ApiModel("用户中心的用户id VO类")
public class UcUserIdVO {

    @ApiModelProperty("用户中心的患者用户id")
    private Long ucPatientId;

    @ApiModelProperty("用户中心的医生用户id")
    private Long ucDoctorId;

    @ApiModelProperty("用户中心的健康管家ID")
    private Long ucBusinessId;
}
