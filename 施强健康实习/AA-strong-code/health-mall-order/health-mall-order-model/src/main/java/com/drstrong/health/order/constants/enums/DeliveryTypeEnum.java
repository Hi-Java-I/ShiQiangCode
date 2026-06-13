package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName: DeliveryTypeEnum
 * @Author:fant
 * @Description: 配送方式枚举类
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum DeliveryTypeEnum implements BaseCode<Integer, String> {

    /**
     * 物流配送
     */
    LOGISTICS_DELIVERY(1, "物流配送"),

    /**
     * 无需配送:虚拟订单
     */
    NOT_DELIVERY(1, "无需配送");

    private Integer code;

    private String name;

    /**
     * 根据订单类型获取订单配送方式
     *
     * @param orderType
     * @return
     */
    public static DeliveryTypeEnum orderTypeToDeliveryType(Integer orderType) {
        if (OrderTypeEnum.VIRTUAL_ORDER.getCode().equals(orderType)) {
            return NOT_DELIVERY;
        }
        return LOGISTICS_DELIVERY;
    }

}
