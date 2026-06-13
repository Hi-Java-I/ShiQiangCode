package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FollowingPushCompletedEventReqMqMsg extends CommonWorkOrderMqMsg {
    @ApiModelProperty("随访计划id")
    private Long follUpPlanId;

    @ApiModelProperty("随访计划流程id")
    private Long follUpPlanFlowId;

    @ApiModelProperty("疗效跟踪第N次")
    private Integer followingTimes;

    @Override
    public String getMessageId() {
        return String.valueOf(follUpPlanId);
    }
}
