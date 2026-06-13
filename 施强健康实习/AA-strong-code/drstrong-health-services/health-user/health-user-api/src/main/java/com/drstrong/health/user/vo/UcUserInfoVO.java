package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel
public class UcUserInfoVO {

    @ApiModelProperty("用户类型")
    private List<Integer> accountType;

    @ApiModelProperty("用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("ERP ID")
    private String erpId;

    @ApiModelProperty("用户名")
    private String nickname;

    @ApiModelProperty("用户真实姓名")
    private String realName;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("身份证")
    private String idCard;

    @ApiModelProperty("性别 0：男性 1：女性 2：未知")
    private Integer gender;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("头像地址")
    private String headUrl;

    @ApiModelProperty("状态  0：禁用   1：正常")
    private Integer accountStatus;
}
