package com.naiterui.ehp.bs.patient.bo.workorder;

import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderBaseRequest implements Serializable {

    /**
     * 事件名称
     */
    private String eventName;

    /**
     * 租户id(1:施强健康)
     */
    private static final Integer tenantId = 1;

    /**
     * 事件请求id
     */
    private Long requestId;

    /**
     * 工单id
     */
    private Long workOrderId;
}
