package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author liping
 * @since 2022/3/25
 */
@Data
@ApiModel("手动转交工单请求类")
public class TransferOrderRequest {

    @ApiModelProperty(value = "用户中心id", required = true)
    @NotNull(message = "用户中心id不能为空")
    private Long ucUserId;

    @ApiModelProperty(value = "工单id集合", required = true)
    @NotNull(message = "需要转交的所有工单id")
    private List<Long> workOrderIdList;

    @ApiModelProperty(value = "转交对象id", required = true)
    @NotNull(message = "转交对象id不能为空")
    private Long transferAllotId;

    @ApiModelProperty(value = "转交备注")
    private String transferRemark;

    @ApiModelProperty(value = "用户名称")
    private String userName;

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

}
