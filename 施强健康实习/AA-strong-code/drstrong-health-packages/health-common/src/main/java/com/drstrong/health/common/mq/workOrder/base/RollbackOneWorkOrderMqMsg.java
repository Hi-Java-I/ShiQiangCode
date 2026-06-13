package com.drstrong.health.common.mq.workOrder.base;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liping
 * @version 1.0
 * @title RollbackOneWorkOrderMqMsg
 * @description
 * @create 2023/11/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RollbackOneWorkOrderMqMsg extends BaseMessage {

    /**
     * 健管用户中心id
     */
    private Long ucUserId;

    /**
     * 健管erpid
     */
    private String erpId;

    /**
     * 当前处理工单id
     */
    private Long workOrderId;

}
