package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName: DeliveryTypeEnum
 * @Author:fant
 * @Description: 收货人订单类型：0购物订单 1退货订单
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum OrderReceiverTypeEnum implements BaseCode<Integer,String> {

    /**
     * 购物订单
     * */
    SHOPPING_ORDER(0,"购物订单"),
    REFUND_ORDER(1,"退货订单"),
    ;
    private Integer code;

    private String name;
}
