package com.drstrong.health.user.dto.response.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ActivityProjectDoctorDetailResponse {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生用户id")
    private Long ucUserId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("认证状态")
    private Integer authStatus;

    @ApiModelProperty("认证状态str")
    private String authStatusStr;

    @ApiModelProperty("平台临税状态")
    private Integer taxStatus;

    @ApiModelProperty("平台临税状态")
    private String taxStatusStr;

    @ApiModelProperty("三方注册状态")
    private Integer registerStatus;

    @ApiModelProperty("三方注册状态str")
    private String registerStatusStr;

    @ApiModelProperty("数字营销医生单人开关 0关闭 1开启")
    private Integer backlogFlag;

}
