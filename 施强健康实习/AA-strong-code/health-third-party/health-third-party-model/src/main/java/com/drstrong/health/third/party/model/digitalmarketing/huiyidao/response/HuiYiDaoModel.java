package com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response;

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
@ApiModel("慧医道返回类")
public class HuiYiDaoModel {

    @ApiModelProperty("慧医道⽤户ID")
    private String openId;

    @ApiModelProperty("慧医道⽤户登录⼿机号")
    private String telephone;

    @ApiModelProperty("慧医道登录Token")
    private String access_token;

    @ApiModelProperty("慧医道是否存在待领取奖励")
    private Boolean reward;
}
