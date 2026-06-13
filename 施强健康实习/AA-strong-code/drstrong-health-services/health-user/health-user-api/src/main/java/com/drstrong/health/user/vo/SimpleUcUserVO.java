package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("用户中心简单VO类")
public class SimpleUcUserVO {

    @ApiModelProperty("用户中心id")
    private Long id;

    @ApiModelProperty("用户昵称")
    private String nickname;

    @ApiModelProperty("用户真实姓名")
    private String realName;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("性别 0：男性 1：女性 2：未知")
    private Integer gender;

    @ApiModelProperty("erpId")
    private String erpId;
}
