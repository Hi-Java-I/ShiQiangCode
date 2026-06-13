package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PatientBaseInfoDTO {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("真实姓名")
    private String name;

    @ApiModelProperty("昵称")
    private String nickName;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("手机号(隐藏)")
    private String hidePhone;

    @ApiModelProperty("性别  0：女 1：男  2：未知")
    private Integer gender;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("身高")
    private Integer height;

    @ApiModelProperty("体重")
    private Integer weight;

    @ApiModelProperty("城市信息")
    private Integer cityId;

    @ApiModelProperty("婚姻状况：0未婚；1已婚")
    private Integer maritalStatus;

    @ApiModelProperty("ucUserId")
    private Long ucUserId;
}
