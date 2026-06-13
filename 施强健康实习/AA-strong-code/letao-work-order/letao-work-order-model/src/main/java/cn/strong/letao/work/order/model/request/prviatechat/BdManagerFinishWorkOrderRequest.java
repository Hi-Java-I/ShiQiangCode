package cn.strong.letao.work.order.model.request.prviatechat;

import cn.strong.letao.work.order.constants.PrivateChatWorkOrderEventType;
import cn.strong.letao.work.order.model.request.WorkOrderEventRequest;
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

    @ApiModelProperty(hidden = true)
    private Integer eventType;

    @ApiModelProperty(value = "用户ID", hidden = true)
    private Long userId;

    public BdManagerFinishWorkOrderRequest() {
        this.eventType = PrivateChatWorkOrderEventType.BD_MANAGER_FINISH_WORK_ORDER.getCode();
    }

    @Override
    public Long getWorkOrderId() {
        return null;
    }

}
