package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * @author huangpeng
 * @description 确认订单异常类型
 * @since 2023/11/1
 */
@Getter
@AllArgsConstructor
public enum OrderConfirmErrorType implements BaseCode<Integer, String> {

    OTHER(0, "其他异常"),
    LACK_OF_STOCK(1, "库存不足"),
    SKU_NOT_EXIST(2, "药品不存在"),
    SKU_DOWN(3, "已下架"),
    CHINESE_PRESCRIPTION_SKU_ERROR(5, "中药处方商品异常"),
    ;

    private final Integer code;
    private final String name;

    public static OrderConfirmErrorType getEnumByCode(Integer code) {
        return Stream.of(OrderConfirmErrorType.values())
                .filter(typeEnum -> Objects.equals(typeEnum.getCode(), code))
                .findFirst().orElse(null);
    }

}
