package com.drstrong.health.assistant.model.request.docking.prviatechat;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/20 16:52.
 */
@Data
public class DefaultWorkOrderEventRequest {
    @ApiModelProperty(value = "事件类型", required = true)
    private Integer eventType;
    @ApiModelProperty("工单ID")
    private Long workOrderId;
}
