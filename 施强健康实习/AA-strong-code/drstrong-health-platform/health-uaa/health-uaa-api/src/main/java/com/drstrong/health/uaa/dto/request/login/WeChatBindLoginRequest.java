package com.drstrong.health.uaa.dto.request.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class WeChatBindLoginRequest extends LoginRequest {
    @NotEmpty(message = "code不能为空")
    @ApiModelProperty(value = "授权码", required = true)
    private String authCode;
    @ApiModelProperty(value = "手机号", required = true)
    private String mobile;
    @ApiModelProperty(value = "验证码", required = true)
    private String smsCode;
}
