package com.drstrong.health.order.third.logistics.ems.enums;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 发货编码 枚举类
 * @author: Mars
 * @date: 2021/12/25 23:55
 */
@Getter
@AllArgsConstructor
public enum DeliveryCodeEnum implements BaseCode<String, String> {
    /**
     * 收寄
     */
    PICKUP("10", "收寄"),
    /**
     * 运输
     */
    TRANSPORT("20", "运输"),
    /**
     * 交航
     */
    DELIVERY("30", "交航"),
    /**
     * 启运
     */
    DEPARTURE("40", "启运"),
    /**
     * 到达寄达地
     */
    ARRIVED_DESTINATION("50", "到达寄达地"),
    /**
     * 到达投递局
     */
    ARRIVED_DELIVERY_OFFICE("60", "到达投递局"),
    /**
     * 派件
     */
    DISPATCH("70", "派件"),
    /**
     * 签收/妥投
     */
    RECEIVED("80", "签收/妥投");

    private final String code;

    private final String name;

}
