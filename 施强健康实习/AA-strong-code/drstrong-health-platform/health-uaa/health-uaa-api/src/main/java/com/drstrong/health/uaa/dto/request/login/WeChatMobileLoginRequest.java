package com.drstrong.health.uaa.dto.request.login;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class WeChatMobileLoginRequest extends LoginRequest {
    @NotEmpty(message = "code不能为空")
    @ApiModelProperty(value = "微信授权码", required = true)
    private String code;
    @ApiModelProperty(value = "加密数据", required = false)
    private String encryptedData;
    @ApiModelProperty(value = "加密算法的初始向量", required = false)
    private String iv;
    @ApiModelProperty(value = "手机号", required = false)
    private String mobile;
    @ApiModelProperty(value = "验证码", required = false)
    private String smsCode;
}
