package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 订单状态变更事件请求参数
 */
@Data
public class OrderStatusChangeEventReq extends WorkOrderEventReq {
    @ApiModelProperty("处方id")
    private Long prescriptionId ;
    @ApiModelProperty("处方状态: 已全部购买,部分购买 1:已作废,已失效")
    private Integer prescriptionStatus;
}