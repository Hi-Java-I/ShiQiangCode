package com.drstrong.health.third.party.model.digitalmarketing.healthtask.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/4/7 20:38
 * @ClassName: BuildThirdPartyUrlResponse
 * @Description : 拼接三方免登录URL返回类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("拼接三方免登录URL返回类")
public class BuildThirdPartyUrlResponse {

    @ApiModelProperty("拼接好的三方跳转URL")
    private String url;
}
