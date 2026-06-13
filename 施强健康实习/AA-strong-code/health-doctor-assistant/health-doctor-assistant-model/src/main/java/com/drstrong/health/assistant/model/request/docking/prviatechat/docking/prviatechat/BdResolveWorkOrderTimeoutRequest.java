package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat;

import com.drstrong.health.assistant.model.request.docking.prviatechat.WorkOrderEventRequest;
import lombok.Data;

import java.io.Serializable;

/**
 * BD处理工单超时请求参数
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/19 13:34.
 */
@Data
public class BdResolveWorkOrderTimeoutRequest implements WorkOrderEventRequest, Serializable {
    private Long workOrderId;
    private Integer eventType;

    public BdResolveWorkOrderTimeoutRequest() {
//        this.eventType = PrivateChatWorkOrderEventType.BD_RESOLVE_WORK_ORDER_TIMEOUT.getCode();
        this.eventType = 3;
    }
}
