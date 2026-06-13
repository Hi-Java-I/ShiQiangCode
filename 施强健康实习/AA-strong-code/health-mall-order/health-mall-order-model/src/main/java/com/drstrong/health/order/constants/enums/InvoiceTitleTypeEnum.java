package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 发票抬头类型 枚举类
 * @author: Mars
 * @date: 2021/12/25 23:55
 */
@Getter
@AllArgsConstructor
public enum InvoiceTitleTypeEnum implements BaseCode<Integer, String> {
    /**
     *
     */
    PERSONAGE_INVOICE(0, "个人或事业单位"),
    COMPANY_INVOICE(1, "企业");

    private final Integer code;

    private final String name;

}
