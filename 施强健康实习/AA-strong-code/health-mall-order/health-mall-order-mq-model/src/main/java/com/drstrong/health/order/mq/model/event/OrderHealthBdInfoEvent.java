package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @ClassName: OrderHealthBdInfoEvent
 * @Author:fant
 * @Description: 发送健康辅助方信息，生成维表的事件
 * @Date:Create in 10:29 2022/1/14
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderHealthBdInfoEvent extends BaseMessage {
    private static final long serialVersionUID = -3187918501886724729L;

    @ApiModelProperty(value = "业务类型 1:处方，2 订单;3:商城中药订单")
    private Integer category;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "父处方编号")
    private String parentInstanceSn;
    @ApiModelProperty(value = "订单号,处方维表时是处方编号,以前的命名很混乱..")
    private String orderSn;
    @ApiModelProperty(value = "订单id,处方维表时是处方id,以前的命名很混乱..")
    private Long orderId;
    @ApiModelProperty(value = "0 开具人 1 权属人")
    private Integer doctorType = 0;

    @ApiModelProperty(value = "订单创建时间")
    private Long createdAt;
}
