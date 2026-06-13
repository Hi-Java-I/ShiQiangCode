package com.drstrong.health.third.party.model.digitalmarketing.healthway.response;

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
@ApiModel("健康之路返回类")
public class HealthWayModel {

    @ApiModelProperty("第三方用户ID")
    private String openId;
    @ApiModelProperty("第三方登录手机号")
    private String telephone;
}
