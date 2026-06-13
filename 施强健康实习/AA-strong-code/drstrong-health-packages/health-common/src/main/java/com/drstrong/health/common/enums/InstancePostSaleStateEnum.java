package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum InstancePostSaleStateEnum {

    UN_PURCHASED(0, "无售后"),
    IN_AFTER_SALES(1, "售后中"),
    PARTIAL_PURCHASE(2, "部分售后"),
    ALL_PURCHASE(3, "全部售后");

    private Integer value;

    private String name;
}
