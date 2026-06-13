package com.drstrong.health.uaa.dto.request.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class AppleLoginRequest extends LoginRequest {
    @NotEmpty(message = "苹果ID不能为空")
    @ApiModelProperty(value = "苹果ID", required = true)
    private String appleId;

    @NotEmpty(message = "邮箱不能为空")
    @ApiModelProperty(value = "邮箱", required = true)
    private String email;
}
