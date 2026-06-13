package com.drstrong.health.common.mq;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationPushMqMsg extends BaseMessage {
    public final static Integer PUSH_TYPE_FINISH = 1;
    public final static Integer PUSH_TYPE_ROLL_BACK = 2;
    public final static Integer PUSH_TYPE_TRANSFER = 3;

    @ApiModelProperty("触发推送类型 1:完成工单 2:工单回滚 3:转交工单")
    private Integer pushType;
    @ApiModelProperty("工单ID")
    private  Long workOrderId;

    @ApiModelProperty("满意度评价推送类型：0-正常推送 1-系统推送")
    private Integer evaluationPushType = 0;
}
