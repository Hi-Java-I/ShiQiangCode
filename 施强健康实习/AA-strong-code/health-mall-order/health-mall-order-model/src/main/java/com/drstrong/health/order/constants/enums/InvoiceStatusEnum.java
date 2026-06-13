package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @ClassName: InvoiceStatusEnum
 * @Author:fant
 * @Description: 发票状态枚举类
 * @Date:Create in 17:50 2021/12/16
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum InvoiceStatusEnum implements BaseCode<Integer, String> {

    /**
     * 待开票
     */
    CANNOT_INVOICE(0,"不可开票"),
    WAIT_INVOICE(1,"待开票"),
    IN_INVOICE(2,"开票中"),
    INVOICE_SUCCESS(3,"开票成功"),
    INVOICE_FAIL(4,"开票失败"),
    INVOICE_SUCCESS_SIGNATURE_FAIL(5,"开票成功签章失败");

    private final Integer code;

    private final String name;

    public static InvoiceStatusEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (InvoiceStatusEnum value : InvoiceStatusEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }

}