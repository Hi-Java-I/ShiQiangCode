package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 复诊日期-不同意/未确认工单（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowupDateDisagreeOrUnConfirmCreateMqMsg extends CommonCreateWorkOrderMqMsg {

    @ApiModelProperty("预约单id")
    private Long cureReserveId;

    @ApiModelProperty("不同意/未确认用户类型")
    private Integer accountType;

    @ApiModelProperty("小结id")
    private String chatSummaryId;

}
