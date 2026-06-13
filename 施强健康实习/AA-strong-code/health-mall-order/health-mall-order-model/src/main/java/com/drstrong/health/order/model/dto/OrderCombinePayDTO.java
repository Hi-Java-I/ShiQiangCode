package com.drstrong.health.order.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderCombinePayDTO {
    /**
     * 虚拟父订单编号
     */
    private String orderSn;
    /**
     * b2c父订单id
     */
    private Long b2cOrderId;
    /**
     * 虚拟父订单状态：1待支付；2已支付；5已取消；默认1
     */
    private Integer orderStatus;
    /**
     * 实际支付总金额
     */
    private Integer payTotalAmount;
    /**
     * 运费金额
     */
    private Integer deliveryAmount;
}
