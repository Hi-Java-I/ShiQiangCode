package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonInvalidWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 复诊日期-不同意/未确认工单（失效）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowupDateDisagreeOrUnConfirmInvalidMqMsg extends CommonInvalidWorkOrderMqMsg {

    @ApiModelProperty("预约单id")
    private Long cureReserveId;

    @ApiModelProperty("不同意/未确认用户类型")
    private Integer accountType;

}
