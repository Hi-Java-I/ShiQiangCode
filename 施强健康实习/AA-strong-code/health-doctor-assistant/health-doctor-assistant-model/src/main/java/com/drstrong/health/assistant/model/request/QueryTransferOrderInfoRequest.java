package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author liping
 * @since 2022/3/25
 */
@Data
@ApiModel("查询转交工单相关信息请求类")
public class QueryTransferOrderInfoRequest {

    @ApiModelProperty(value = "工单状态", required = true)
    @NotNull(message = "工单状态不能为空")
    private Integer workOrderStatus;

    @ApiModelProperty(value = "转交id", required = true)
    @NotNull(message = "转交id不能为空")
    private Long transferId;

}
