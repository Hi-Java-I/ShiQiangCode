package com.drstrong.health.common.mq.workOrder.base;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liping
 * @version 1.0
 * @title AllocateOneWorkOrderMqMsg
 * @description
 * @create 2023/11/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllocateOneWorkOrderMqMsg extends BaseMessage {

    /**
     * 健管erpid
     */
    private String erpId;

    /**
     * 健管名
     */
    private String userName;

}
