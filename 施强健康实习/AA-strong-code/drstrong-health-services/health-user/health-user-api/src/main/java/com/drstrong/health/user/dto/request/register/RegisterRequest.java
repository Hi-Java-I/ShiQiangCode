package com.drstrong.health.user.dto.request.register;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class RegisterRequest {
    @NotEmpty(message = "账号类别不能为空")
    @ApiModelProperty(value = "账号类别 1 患者 2 医生", required = true)
    private Integer accountType;

    @NotEmpty(message = "平台类型不能为空")
    @ApiModelProperty(value = "平台类型 1 APP 2 微信小程序 3 微信公众号(桐庐) 4 微信公众号(海南) 5 PC端 6 支付宝", required = true)
    private Integer platformType;
}
