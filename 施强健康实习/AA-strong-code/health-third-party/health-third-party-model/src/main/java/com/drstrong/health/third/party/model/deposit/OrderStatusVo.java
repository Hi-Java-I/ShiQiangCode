package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/16
 */
@Data
public class OrderStatusVo {

    /**
     * 订单ID
     */
    private Long id;
    /**
     * 订单编号
     */
    private String orderSn;
    /**
     * 父订单编号，如果是父订单，则此值为0
     */
    private String parentOrderSn;
    /**
     * 订单状态，1：待支付，2：待发货；3.待收货；4:已完成；5：已取消；默认为1待付款
     */
    private Integer orderStatus;
    /**
     * (11, "待支付"),(12,"支付失败"),
     * (21,"待发货：待审核"),(22,"待发货：系统自动审核通过"),(23,"待发货：客服手动审核通过"),(24,"待发货：推送三方系统中"),(25,"待发货：推送订单成功"),(26,"待发货：推送订单失败"),(27,"待发货：三方药房接收成功"),(28,"待发货：三方药房接收失败"),
     * (31,"待收货：有物流信息"),(32,"待收货：无物流信息"),
     * (41, "已完成"),
     * (51,"已取消：系统自动取消"),(52,"已取消：客服审核手动取消"),(53,"已取消：用户手动取消"),(54,"已取消：全额退款取消"),(55,"已取消：三方系统取消"),默认为11待付款
     */
    private Integer orderSubStatus;

}
