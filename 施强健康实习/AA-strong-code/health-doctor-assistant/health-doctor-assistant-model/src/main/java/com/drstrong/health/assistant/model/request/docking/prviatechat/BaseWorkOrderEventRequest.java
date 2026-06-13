package com.drstrong.health.assistant.model.request.docking.prviatechat;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 10:41.
 */
@Data
public class BaseWorkOrderEventRequest implements WorkOrderEventRequest {
    private Long workOrderId;
    private Integer eventType;
    private LocalDateTime createTime;
}
