package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 发票按钮
 */
@Getter
@AllArgsConstructor
public enum InvoiceButtonEnum {
    WAIT_INVOICE(1,"开具发票"),
    IN_INVOICE(2,"开票中"),
    VIEW_INVOICE(3,"查看发票");

    public final Integer code;

    public final String content;
}
