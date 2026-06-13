package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("定时任务复诊提醒失效批量")
public class ReminderInvalidEventBatchReq extends WorkOrderEventReq {

    /**
     * 工单Id
     */
    private Long workOrderId;

    /**
     * 工单标签 6:已失效(处理前)7:已失效(处理后)
     */
    private Integer stateTag;


    /**
     * 工单流程
     */
    private WorkOrderContent content;
}
