package com.drstrong.health.common.mq.workOrder.warningTip;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liping
 * @version 1.0
 * @title WarningTipByPullingMqMsg
 * @description
 * @create 2023/11/29
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class WarningTipByPullingMqMsg extends BaseMessage {

    private Long ucUserId;

}
