package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @description: 发票类型 枚举类
 * @author: Mars
 * @date: 2021/12/25 23:55
 */
@Getter
@AllArgsConstructor
public enum InvoiceTypeEnum implements BaseCode<Integer, String> {
    /**
     * 正票
     */
    POSITIVE_INVOICE(1, "正票"),
    RED_INVOICE(2, "红票");

    private final Integer code;

    private final String name;

    public static InvoiceTypeEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (InvoiceTypeEnum value : InvoiceTypeEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }

}
