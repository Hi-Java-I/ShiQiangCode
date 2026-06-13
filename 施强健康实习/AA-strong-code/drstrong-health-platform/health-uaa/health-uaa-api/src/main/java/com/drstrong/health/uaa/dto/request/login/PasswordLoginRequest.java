package com.drstrong.health.uaa.dto.request.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class PasswordLoginRequest extends LoginRequest {
    @NotEmpty(message = "手机号不能为空")
    @ApiModelProperty(value = "手机号", required = false)
    private String mobile;

    @NotEmpty(message = "用户名")
    @ApiModelProperty(value = "用户名，医生助手/销售端为erpId, 合作医院为用户名", required = false)
    private String userName;

    @NotEmpty(message = "密码不能为空")
    @ApiModelProperty(value = "密码", required = true)
    private String password;

    @ApiModelProperty(value = "验证码")
    private String captcha;

    @ApiModelProperty(value = "验证码UUID")
    private String captchaUuId;
}
