package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("定时任务复诊提醒自动完成批量")
public class ReminderAutoCompleteEventReq extends WorkOrderEventReq {
    /**
     * 工单Id
     */
    private Long workOrderId;
    /**
     * 工单主状态
     */
    private Integer state;

    /**
     * 工单流程
     */
    private WorkOrderContent content;
}
