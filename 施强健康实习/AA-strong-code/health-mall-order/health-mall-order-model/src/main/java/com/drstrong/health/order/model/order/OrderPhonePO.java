package com.drstrong.health.order.model.order;

import lombok.Data;

/**
 * @author admin
 * @Date: 2020/8/11
 */
@Data
public class OrderPhonePO {
    /**
     * 订单编号
     */
    private String orderSn;
    /**
     * 手机号
     */
    private String phone;
}