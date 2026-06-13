package cn.strong.letao.work.order.model.request.complete;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 患者购买处方事件
 */
@Data
public class PrescriptionBuyEventReq extends WorkOrderEventReq {
    @ApiModelProperty("处方id")
    private Long prescriptionId ;
    @ApiModelProperty("内容")
    private WorkOrderContent content;
}
