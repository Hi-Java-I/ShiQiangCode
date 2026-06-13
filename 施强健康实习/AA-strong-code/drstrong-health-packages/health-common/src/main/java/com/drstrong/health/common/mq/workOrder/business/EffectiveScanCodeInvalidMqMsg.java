package com.drstrong.health.common.mq.workOrder.business;

import com.drstrong.health.common.mq.workOrder.base.CommonInvalidWorkOrderMqMsg;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 有效扫码工单（失效）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class EffectiveScanCodeInvalidMqMsg extends CommonInvalidWorkOrderMqMsg {


}
