package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 退款工单失效事件
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RefundInvalidEventReq extends WorkOrderEventReq {
    @ApiModelProperty("处方编号")
    private String serialNumber;
    @ApiModelProperty("售后单编号")
    private String afterSaleNumber;
    @ApiModelProperty("随访计划id")
    private Long follUpPlanId;
}
