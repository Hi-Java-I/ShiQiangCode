package com.drstrong.health.assistant.model.request.docking.prviatechat;

import lombok.Data;

/**
 * 工单事件请求
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 10:32.
 */
public interface WorkOrderEventRequest {
    /**
     * 事件类型
     *
     * @return
     */
    Integer getEventType();

    /**
     * 工单ID
     *
     * @return
     */
    Long getWorkOrderId();

    @Data
    public class Default implements WorkOrderEventRequest {
        private Integer eventType;
        private Long workOrderId;

    }

}
