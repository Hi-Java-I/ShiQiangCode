package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PrescriptionWaitPurchaseNumInvalidEventReq extends WorkOrderEventReq {

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String endTime;
}
