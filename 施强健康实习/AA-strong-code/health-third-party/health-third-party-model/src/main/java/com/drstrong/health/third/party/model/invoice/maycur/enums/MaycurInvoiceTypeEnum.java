package com.drstrong.health.third.party.model.invoice.maycur.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * 发票类型
 *
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/9/07 16:27
 */
@Getter
@AllArgsConstructor
public enum MaycurInvoiceTypeEnum {
    VAT_PAPER("VAT_PAPER", "增值税普通发票(纸质)"),
    VAT_ELECTRONIC("VAT_ELECTRONIC", "增值税普通发票(电子)"),
    SPECIAL_VAT_PAPER("SPECIAL_VAT_PAPER", "增值税专用发票(纸质)"),
    SPECIAL_VAT_ELECTRONIC("SPECIAL_VAT_ELECTRONIC", "增值税电子专用发票"),
    VAT_PAPER_MINUS("VAT_PAPER_MINUS", "增值税电子普通发票(负数)"),
    VAT_ELECTRONIC_MINUS("VAT_ELECTRONIC_MINUS", "增值税电子普通发票(负数)"),
    SPECIAL_VAT_PAPER_MINUS("SPECIAL_VAT_PAPER_MINUS", "增值税专用发票(负数)"),
    SPECIAL_VAT_ELECTRONIC_MINUS("SPECIAL_VAT_ELECTRONIC_MINUS", "增值税电子专用发票(负数)"),
    CI("CI", "商业发票"),
    ELECTRONIC_VAT("ELECTRONIC_VAT", "电子发票(普通发票) （税号开通全电）"),
    ELECTRONIC_SPACIAL_VAT("ELECTRONIC_SPACIAL_VAT", "电子发票(增值税专票)（税号开通全电）"),
    ELECTRONIC_VAT_MINUS("ELECTRONIC_VAT_MINUS", "电子发票(普通发票)（负数）（税号开通全电）"),
    ELECTRONIC_SPACIAL_VAT_MINUS("ELECTRONIC_SPACIAL_VAT_MINUS", "电子发票(增值税专票)（负数）（税号开通全电）"),
    ;

    private final String value;
    private final String description;


}
