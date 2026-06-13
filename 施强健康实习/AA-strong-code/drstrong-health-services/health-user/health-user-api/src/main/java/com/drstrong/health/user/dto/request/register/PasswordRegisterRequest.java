package com.drstrong.health.user.dto.request.register;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PasswordRegisterRequest extends RegisterRequest {
    // 医生端使用
    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("验证码")
    private String smsCode;

    @ApiModelProperty("密码-医生端使用后面重构")
    private String pwd;

    @ApiModelProperty("盐")
    private String salt;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("密码")
    private String password;
}
