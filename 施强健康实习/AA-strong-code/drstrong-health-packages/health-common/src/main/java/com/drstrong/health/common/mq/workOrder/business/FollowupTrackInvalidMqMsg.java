package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonInvalidWorkOrderMqMsg;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 复诊跟踪工单（失效）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowupTrackInvalidMqMsg extends CommonInvalidWorkOrderMqMsg {


}
