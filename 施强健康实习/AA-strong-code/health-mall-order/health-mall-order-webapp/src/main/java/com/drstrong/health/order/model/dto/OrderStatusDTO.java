package com.drstrong.health.order.model.dto;

import com.drstrong.health.order.constants.enums.OrderOperateTypeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName: OrderStatusDTO
 * @Author:fant
 * @Description: 订单状态处理dto
 * @Date:Create in 15:38 2021/12/20
 * @version: v1.0
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderStatusDTO implements Serializable {
    private static final long serialVersionUID = 1006686813251023620L;
    /**
     * 订单id
     */
    private List<String> orderSns;
    /**
     * 状态机restore读取的状态
     */
    private OrderStatusEnum orderMachineReadStatus;
    /**
     * 订单父状态 操作前
     */
    private OrderStatusEnum beforeOrderParentStatus;
    /**
     * 订单子状态 操作前
     */
    private OrderStatusEnum beforeOrderSubStatus;
    /**
     * 订单父状态 操作后
     */
    private OrderStatusEnum afterOrderParentStatus;
    /**
     * 订单子状态 操作后
     */
    private OrderStatusEnum afterOrderSubStatus;
    /**
     * 支付状态
     */
    private PayNotifyBusinessMsg payMessage;

    /**
     * 订单支付状态 {@link com.drstrong.health.order.constants.enums.PayStatusEnum}
     */
    private Integer orderPayStatus;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 订单点评
     */
    private String reviewContent;

    /**
     * 修改人类型
     * {@link OrderOperateTypeEnum}
     */
    private Integer operateUserType;

    /**
     * 发货时间
     */
    private LocalDateTime deliveryTime;

    /**
     * 确认收货时间
     */
    private LocalDateTime receiverTime;

    /**
     * 订单完成时间
     */
    private LocalDateTime completedTime;

    /**
     * 备注
     */
    private String content;

    public OrderStatusDTO(List<String> orderSns,OrderStatusEnum orderMachineReadStatus,OrderStatusEnum orderParentStatus, OrderStatusEnum orderSubStatus, PayNotifyBusinessMsg payMessage, LocalDateTime changedAt, Long changedBy) {
        this.orderSns = orderSns;
        this.orderMachineReadStatus = orderMachineReadStatus;
        this.beforeOrderParentStatus = orderParentStatus;
        this.beforeOrderSubStatus = orderSubStatus;
        this.payMessage = payMessage;
        this.changedAt = Objects.isNull(changedAt) ? LocalDateTime.now() : changedAt;
        this.changedBy = changedBy;
    }

    public OrderStatusDTO(List<String> orderSns, OrderStatusEnum orderParentStatus, OrderStatusEnum orderSubStatus, PayNotifyBusinessMsg payMessage) {
        this.orderSns = orderSns;
        this.afterOrderParentStatus = orderParentStatus;
        this.afterOrderSubStatus = orderSubStatus;
        this.payMessage = payMessage;
    }
}
