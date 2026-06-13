package com.drstrong.health.common.mq.workOrder.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单事件MQ传输公共基类（创建）
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CommonCreateWorkOrderMqMsg extends CommonWorkOrderMqMsg{

    @ApiModelProperty("小结id")
    private String chatSummaryId;

}
