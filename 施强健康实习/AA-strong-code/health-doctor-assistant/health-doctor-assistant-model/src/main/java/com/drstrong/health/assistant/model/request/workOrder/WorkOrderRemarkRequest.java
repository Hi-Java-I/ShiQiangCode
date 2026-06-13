package com.drstrong.health.assistant.model.request.workOrder;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName WorkOrderRemarkRequest
 * @Description
 * @Author xuchenkang
 * @Date 2024/6/24 14:19
 */
@Data
public class WorkOrderRemarkRequest implements Serializable {
    private static final long serialVersionUID = 2024062414195235213L;

    private Long workOrderId;

    private String remark;
}
