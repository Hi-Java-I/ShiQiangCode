package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2024/4/24 11:09
 */
@ApiModel("复诊提醒BD工单失效请求对象")
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowupReminderBdInvalidEventReq extends WorkOrderEventReq {

    @ApiModelProperty("往前推多少小时")
    private Integer prevHours;

    @ApiModelProperty("订单ID")
    private Long orderId;
}
