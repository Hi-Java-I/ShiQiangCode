package cn.strong.letao.work.order.model.request.overdue;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * 过期事件参数
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OverdueEventReq extends WorkOrderEventReq {

    @ApiModelProperty("待支付-销售未处理时间-过期时间:分钟")
    private Integer noDealMinute=60*2;

    @ApiModelProperty("续方工单-销售未处理时间-过期时间:分钟")
    private Integer renewalNoDealMinute;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;

    @ApiModelProperty("工单业务类型列表")
    private Set<Integer> businessTypes;

    @ApiModelProperty("工单类型")
    private Integer type;

    @ApiModelProperty("工单类型列表")
    private Set<Integer> types;

    @ApiModelProperty("查询状态")
    private Integer state;

    @ApiModelProperty("查询状态列表")
    private Set<Integer> states;
}
