package com.drstrong.health.assistant.model.request.docking.event;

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

    /**
     * 当前页码
     */
    private Integer curPage;

    /**
     * 当前偏移量
     */
    private Integer offset;

    /**
     * 每页数量
     */
    private Integer pageSize;
}
