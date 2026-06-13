package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 无法处理事件
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UnableDealEventReq extends WorkOrderEventReq {
    @ApiModelProperty("工单id")
    private Long workOrderId;
}
