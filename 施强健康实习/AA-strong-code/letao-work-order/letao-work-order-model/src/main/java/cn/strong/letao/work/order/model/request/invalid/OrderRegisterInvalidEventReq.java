package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("预约挂号失效事件入参")
public class OrderRegisterInvalidEventReq extends WorkOrderEventReq {
    @ApiModelProperty("预约编号")
    private String orderNumber;
}
