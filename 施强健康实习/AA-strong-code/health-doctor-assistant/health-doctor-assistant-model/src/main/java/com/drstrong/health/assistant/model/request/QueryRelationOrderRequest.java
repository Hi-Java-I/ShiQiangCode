package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author liping
 * @since 2022/3/21
 */
@Data
@ApiModel("查询工单在工作台中存在的关联工单请求类")
public class QueryRelationOrderRequest {

    @ApiModelProperty(value = "工单id", required = true)
    @NotNull(message = "工单id不能为空")
    private Long workOrderId;

    @ApiModelProperty(value = "用户中心id", required = true)
    @NotNull(message = "用户中心id不能为空")
    private Long ucUserId;

}
