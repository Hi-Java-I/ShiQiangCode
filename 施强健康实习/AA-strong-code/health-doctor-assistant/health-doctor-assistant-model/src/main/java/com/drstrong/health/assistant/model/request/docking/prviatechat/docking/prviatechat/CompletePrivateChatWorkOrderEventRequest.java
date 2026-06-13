package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.prviatechat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 私聊工单完成事件请求
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/19 11:22.
 */
@ApiModel("私聊工单完成事件请求")
@Data
public class CompletePrivateChatWorkOrderEventRequest implements Serializable {

    @ApiModelProperty("事件")
//    private Integer eventType = PrivateChatWorkOrderEventType.FINISH_WORK_ORDER.getCode();
    private Integer eventType = 2;

    @ApiModelProperty("工单完成状态")
    private Set<WorkOrderCompleteState> completeStates;


    public static CompletePrivateChatWorkOrderEventRequest newInstance(Set<WorkOrderCompleteState> completeStates) {
        CompletePrivateChatWorkOrderEventRequest response = new CompletePrivateChatWorkOrderEventRequest();
        response.setCompleteStates(completeStates);
        return response;
    }

    @Data
    public static class WorkOrderCompleteState implements Serializable {
        @ApiModelProperty("工单ID")
        private Long workOrderId;
        @ApiModelProperty("完成状态，200:已完成;300:已过期;400:已失效;")
        private Integer state;
        @ApiModelProperty("完成时间")
        private LocalDateTime completeTime;
    }

    public static WorkOrderCompleteState newWorkOrderCompleteState(Long workOrderId, Integer state, LocalDateTime completeTime) {
        WorkOrderCompleteState workOrderCompleteState = new WorkOrderCompleteState();
        workOrderCompleteState.setWorkOrderId(workOrderId);
        workOrderCompleteState.setState(state);
        workOrderCompleteState.setCompleteTime(completeTime);
        return workOrderCompleteState;
    }


}
