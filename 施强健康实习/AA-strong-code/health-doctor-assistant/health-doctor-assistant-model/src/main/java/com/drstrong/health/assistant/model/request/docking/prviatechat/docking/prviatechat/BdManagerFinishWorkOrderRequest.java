package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat;//package com.drstrong.health.assistant.model.request.docking.prviatechat;

import com.drstrong.health.assistant.model.request.docking.prviatechat.WorkOrderEventRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * BD管理完成私聊工单请求
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/18 09:10.
 */
@Data
@ApiModel("BD管理完成私聊工单请求")
public class BdManagerFinishWorkOrderRequest implements WorkOrderEventRequest, Serializable {
    @ApiModelProperty("工单ID")
    private Set<Long> workOrderIds;

    private Integer eventType;

    @ApiModelProperty("用户ID")
    private Long userId;

    public BdManagerFinishWorkOrderRequest() {
//        this.eventType = PrivateChatWorkOrderEventType.BD_MANAGER_FINISH_WORK_ORDER.getCode();
        this.eventType = 3;
    }

    @Override
    public Long getWorkOrderId() {
        throw new UnsupportedOperationException();
    }

}
