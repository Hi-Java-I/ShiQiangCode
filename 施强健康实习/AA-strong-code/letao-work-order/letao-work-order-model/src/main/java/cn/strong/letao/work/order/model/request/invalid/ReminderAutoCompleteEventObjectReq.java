package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("定时任务复诊提醒自动完成批量对象")
public class ReminderAutoCompleteEventObjectReq extends WorkOrderEventReq {
    /**
     * 工单Id
     */
    private List<ReminderAutoCompleteEventReq> reminderAutoCompleteEventReqs;
}
