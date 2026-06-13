package com.drstrong.health.common.mq.workOrder.base;

import com.drstrong.health.common.enums.RollBackDetailTypeEnum;
import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liping
 * @version 1.0
 * @title RestRollbackWorkOrderMqMsg
 * @description
 * @create 2023/11/21
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RestRollbackWorkOrderMqMsg extends BaseMessage {

    /**
     * 健管erpId
     */
    private String doctorAssistantErpId;

    /**
     * 下线标识
     * 1-正常坐班状态调整，2-强制下线
     */
    private Integer restTypeFlag;

    /**
     * 回滚原因类型：
     * @see RollBackDetailTypeEnum
     */
    private Integer rollBackDetailType;

}
