package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ActivityProjectOrgFromDetail
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/7 14:23
 */
@Data
public class ActivityProjectOrgFromDetail implements Serializable {
    private static final long serialVersionUID = 202504071423523523L;
    @ApiModelProperty("医生用户中心id")
    private String phone;

    @ApiModelProperty("验证码")
    private String verifyCode;

    @ApiModelProperty("姓名")
    private String name;

    @ApiModelProperty("职称")
    private String userOccupation;
}
