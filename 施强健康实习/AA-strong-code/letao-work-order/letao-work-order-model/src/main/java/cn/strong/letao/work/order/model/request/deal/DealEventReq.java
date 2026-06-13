package cn.strong.letao.work.order.model.request.deal;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import lombok.Data;

@Data
public class DealEventReq extends WorkOrderEventReq {

    private Long workOrderId;

    private WorkOrderContent content;
}
