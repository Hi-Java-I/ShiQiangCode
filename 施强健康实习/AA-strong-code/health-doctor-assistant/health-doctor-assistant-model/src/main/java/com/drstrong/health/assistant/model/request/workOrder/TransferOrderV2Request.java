package com.drstrong.health.assistant.model.request.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/12/05
 */
@Data
@ApiModel("手动转交工单请求类")
public class TransferOrderV2Request {

    @ApiModelProperty(value = "需要转交的工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "转交对象ucUserId")
    private Long transferAllotUcUserId;

    @ApiModelProperty(value = "转交备注")
    private String transferRemark;

}
