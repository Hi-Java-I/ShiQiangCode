package com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @Author Zan
 * @Create 2025/4/8 11:49
 * @ClassName: ProjectRewardInfoRequest
 * @Description : 用户项目奖励待领取信息获取请求类
 */
@Data
@ApiModel("用户项目奖励待领取信息获取请求类")
public class ProjectRewardInfoRequest {

    @ApiModelProperty("项目ID")
    @NotEmpty(message = "项目ID不能为空")
    private String projectId;

    @ApiModelProperty("手机号")
    @NotEmpty(message = "手机号不能为空")
    private String mobile;

    @ApiModelProperty(value = "时间戳字符串（毫秒）")
    @NotEmpty(message = "timeStamp不能为空")
    private String timeStamp;
}
