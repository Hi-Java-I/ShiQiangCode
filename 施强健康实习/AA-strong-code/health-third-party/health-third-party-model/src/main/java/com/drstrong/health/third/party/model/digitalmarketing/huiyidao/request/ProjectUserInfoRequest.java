package com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @Author Zan
 * @Create 2025/3/26 9:49
 * @ClassName: ProjectUserInfoRequest
 * @Description : 用户登录信息获取token请求类（前提：已参与项目）
 */
@Data
@ApiModel("用户登录信息获取token请求类")
public class ProjectUserInfoRequest {

    @ApiModelProperty(value = "姓名")
    @NotEmpty(message = "userName不能为空")
    private String userName;

    @ApiModelProperty(value = "手机号")
    @NotEmpty(message = "mobile不能为空")
    private String mobile;

    @ApiModelProperty(value = "时间戳字符串（毫秒）")
    @NotEmpty(message = "timeStamp不能为空")
    private String timeStamp;
}
