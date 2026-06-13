package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("微信OpenId传输类")
public class UcWeixinOpenidDTO {
    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("微信用户openId")
    private String openId;

    @ApiModelProperty("微信用户unionId")
    private String unionId;

    @ApiModelProperty("账号类型 1 患者 2 医生")
    private Integer accountType;

    @ApiModelProperty("平台类型 1 APP 2 微信小程序 3 微信公众号(桐庐) 4 微信公众号(海南) 5 PC端 6 支付宝")
    private Integer platformType;
}
