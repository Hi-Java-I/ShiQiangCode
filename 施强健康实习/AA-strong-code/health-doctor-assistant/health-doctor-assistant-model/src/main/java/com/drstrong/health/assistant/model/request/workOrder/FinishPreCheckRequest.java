package com.drstrong.health.assistant.model.request.workOrder;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author qjf
 * @Date 2025/01/02/11:47
 */
@Data
@ApiModel("判断群组消息是否已读请求类")
public class FinishPreCheckRequest {
    @ApiModelProperty("工单/子工单id")
    private Long workOrderId;
    @ApiModelProperty("类型")
    private Integer type;
}
