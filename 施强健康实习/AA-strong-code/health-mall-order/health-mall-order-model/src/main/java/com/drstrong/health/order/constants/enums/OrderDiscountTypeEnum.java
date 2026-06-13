package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @author huangpeng
 * @description 订单优惠类型枚举
 * @since 2023/10/30
 */
@Getter
@AllArgsConstructor
public enum OrderDiscountTypeEnum implements BaseCode<Integer, String> {

    SKU_PACKAGE_ACTIVITY(1, "商品套餐活动优惠");

    private Integer code;

    private String name;
}
