package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 复诊跟踪工单（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowupTrackCreateMqMsg extends CommonCreateWorkOrderMqMsg {

    @ApiModelProperty("预约单id")
    private Long cureReserveId;

    @ApiModelProperty("小结id")
    private String chatSummaryId;

}
