package com.drstrong.health.common.mq;


import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class SatisfactionEvaluationInvalidCheckMqMsg extends CommonWorkOrderMqMsg {

    @ApiModelProperty("满意度评价id")
    private Long daSatisfactionEvaluationId;

    @ApiModelProperty("消息id")
    private Long msgId;

}
