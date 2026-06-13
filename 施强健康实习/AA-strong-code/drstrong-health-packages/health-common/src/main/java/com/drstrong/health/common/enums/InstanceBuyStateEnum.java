package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum InstanceBuyStateEnum {

    UN_PURCHASED(0, "未购"),
    PARTIAL_PURCHASE(1, "部分购买"),
    ALL_PURCHASE(2, "全部购买"),
    HAS_ORDER_NO_PAY(3, "已下单未支付"),
    ;

    private Integer value;

    private String name;
}
