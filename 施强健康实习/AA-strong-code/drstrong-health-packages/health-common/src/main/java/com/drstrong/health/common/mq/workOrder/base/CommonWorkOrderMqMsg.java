package com.drstrong.health.common.mq.workOrder.base;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工单事件MQ传输公共基类
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CommonWorkOrderMqMsg extends BaseMessage {
    /**
     * 事件名
     * @see cn.strong.letao.work.order.constants.WorkOrderEventType
     */
    private String eventName;
    /**
     * 作用于哪一种工单（业务类型）
     */
    private Integer workOrderBusinessType;
    /**
     * 作用于哪一种工单（类型）
     */
    private Integer workOrderType;
    /**
     * 患者ucId
     */
    private Long ucPatientId;
    /**
     * 医生ucId
     */
    private Long ucDoctorId;
    /**
     * 医生ID
     */
    private Long doctorId;
    /**
     * 患者Id
     */
    private Long patientId;

    /**
     * 流程标题
     */
    private String processTitle;

    /**
     * 原因
     */
    private String reason;
}
