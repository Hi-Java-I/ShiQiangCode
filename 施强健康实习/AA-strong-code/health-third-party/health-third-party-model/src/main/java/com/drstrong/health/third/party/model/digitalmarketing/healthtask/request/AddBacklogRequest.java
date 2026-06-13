package com.drstrong.health.third.party.model.digitalmarketing.healthtask.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @Author Zan
 * @Create 2025/3/25 10:15
 * @ClassName: AddBacklogRequest
 * @Description : 添加医生待办请求类
 */
@Data
@ApiModel("添加医生待办请求类")
public class AddBacklogRequest {

    @ApiModelProperty(value = "待办类型，固定：101代办")
    @NotNull(message = "backlogType不能为空")
    private Integer backlogType;

    @ApiModelProperty(value = "待办指定用户手机号码，实例13000000001")
    @NotEmpty(message = "ownerPhone不能为空")
    private String ownerPhone;

    @ApiModelProperty(value = "待办人类型，固定：0医生")
    @NotNull(message = "backlogOwnerType不能为空")
    private Integer backlogOwnerType;

    @ApiModelProperty(value = "操作类型（默认1），1：生成待办；2：完成待办；3：失效待办")
    private Integer operation;

    @ApiModelProperty(value = "待办标题，最长长度50字符，默认填充‘待办’，会对内容过滤敏感词")
    private String backlogTitle;

    @ApiModelProperty(value = "待办子标题，最长长度50字符，默认填充‘待办’，会对内容过滤敏感词")
    private String backlogSubTitle;

    @ApiModelProperty(value = "待办内容，最大长度500字符（会对内容过滤敏感词）")
    @NotEmpty(message = "backlogContent不能为空")
    private String backlogContent;

    @ApiModelProperty(value = "跳转链接")
    private String backlogUrl;

    @ApiModelProperty(value = "过期时间，示例：2025-10-31 23:59:59")
    @NotEmpty(message = "expiredTime不能为空")
    private String expiredTime;

    @ApiModelProperty(value = "项目ID")
    private String projectId;
}
