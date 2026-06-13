package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat;

import com.drstrong.health.assistant.model.request.docking.prviatechat.WorkOrderEventRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 完成私聊工单请求
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 16:56.
 */
@Data
@ApiModel("完成私聊工单请求")
public class FinishPrivateChatWorkOrderRequest implements WorkOrderEventRequest, Serializable {

    @ApiModelProperty(value = "工单完成者的ERP员工号", required = true)
    private String erpSn;
    @ApiModelProperty(value = "工单完成者角色，可选值：1:BD;2:医助;", required = true)
    private Integer roleId;
    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "事件类型，固定值：2")
    private Integer eventType;

    @ApiModelProperty(value = "工单记录内容", required = true)
    private PrivateChatContent content;

    @ApiModelProperty(value = "工单完成时间", required = true)
    private LocalDateTime completeTime;

    public FinishPrivateChatWorkOrderRequest() {
//        this.eventType = PrivateChatWorkOrderEventType.FINISH_WORK_ORDER.getCode();
        this.eventType = 3;
    }
}
