package com.drstrong.health.third.party.model.digitalmarketing.healthtask.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/4/7 19:28
 * @ClassName: BuildThirdPartyUrlRequest
 * @Description : 拼接三方免登录URL入参
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BuildThirdPartyUrlRequest {

    @ApiModelProperty("三方类型")
    private Integer thirdPartyType;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("手机号")
    private String mobile;

    @ApiModelProperty("三方跳转路径")
    private String thirdPartyUrl;
}
