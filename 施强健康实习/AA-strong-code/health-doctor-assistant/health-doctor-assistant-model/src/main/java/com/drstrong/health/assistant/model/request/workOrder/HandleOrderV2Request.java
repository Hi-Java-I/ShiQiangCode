package com.drstrong.health.assistant.model.request.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/12/05
 */
@Data
@ApiModel("处理工单请求类")
public class HandleOrderV2Request {

    @ApiModelProperty(value = "需要处理的工单id")
    private Long workOrderId;

}
