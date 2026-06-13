package com.drstrong.health.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class WxMaJscode2SessionResultVO implements Serializable {
    private static final long serialVersionUID = 6427588559805512765L;
    @ApiModelProperty("sessionKey")
    private String sessionKey;
    @ApiModelProperty("openid")
    private String openid;
    @ApiModelProperty("unionid")
    private String unionid;
}
