package com.drstrong.health.uaa.dto.request.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class WeChatAuthLoginRequest extends LoginRequest {
    @NotEmpty(message = "code不能为空")
    @ApiModelProperty(value = "微信授权码", required = true)
    private String code;
}
