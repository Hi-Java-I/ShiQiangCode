package com.drstrong.health.uaa.dto.request.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class AliPayAuthLoginRequest extends LoginRequest {
    @NotEmpty(message = "code不能为空")
    @ApiModelProperty(value = "支付宝授权码", required = true)
    private String code;
}
