package com.drstrong.health.assistant.model.request.workOrder;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName WorkOrderFromBdToDaRequest
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/2 14:19
 */
@Data
public class WorkOrderFromBdToDaRequest implements Serializable {
    private static final long serialVersionUID = 202407021530523523L;

    private Long bdWorkOrderId;

    private Long daWorkOrderId;
}
