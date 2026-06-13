package com.drstrong.health.user.dto.request.register;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AliPayRegisterRequest extends RegisterRequest {
    @ApiModelProperty(value = "支付宝userId")
    private String aliPayUserId;
    @ApiModelProperty(value = "绑定的手机号")
    private String mobile;
    @ApiModelProperty(value = "获取用户信息的授权码")
    private String authCode;
}
