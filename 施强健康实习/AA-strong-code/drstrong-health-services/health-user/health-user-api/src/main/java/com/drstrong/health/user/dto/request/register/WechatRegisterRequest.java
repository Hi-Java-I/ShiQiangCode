package com.drstrong.health.user.dto.request.register;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class WechatRegisterRequest extends RegisterRequest {
    @ApiModelProperty(value = "微信unionId")
    private String unionId;
    @ApiModelProperty(value = "微信openId")
    private String openId;
    @ApiModelProperty(value = "绑定的手机号")
    private String mobile;
    @ApiModelProperty(value = "获取用户信息的授权码")
    private String authCode;
}
