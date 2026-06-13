package com.drstrong.health.common.mq.workOrder.base;

import com.drstrong.health.common.mq.BaseMessage;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author liping
 * @version 1.0
 * @title RollbackPendingWorkOrderMqMsg
 * @description
 * @create 2023/11/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RollbackPendingWorkOrderMqMsg extends BaseMessage {

    /**
     * 健管erpId
     */
    private String doctorAssistantErpId;

    /**
     * 工单分配时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date allocateTime;

    /**
     * 工单id
     */
    private Long workOrderId;

}
