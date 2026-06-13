package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author liping
 * @since 2022/4/7
 */
@Data
@ApiModel("根据群组id查询群组成员信息请求类")
public class QueryGroupMembersRequest {

    @ApiModelProperty(value = "群组id", required = true)
    @NotNull(message = "群组id不能为空")
    private String groupId;

}
