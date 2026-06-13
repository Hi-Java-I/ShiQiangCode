package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("定时任务复诊提醒失效批量")
public class ReminderInvalidEventBatchObjectReq extends WorkOrderEventReq {

    /**
     * 工单Id
     */
    private List<ReminderInvalidEventBatchReq> reminderInvalidEventBatchReqs;

}
