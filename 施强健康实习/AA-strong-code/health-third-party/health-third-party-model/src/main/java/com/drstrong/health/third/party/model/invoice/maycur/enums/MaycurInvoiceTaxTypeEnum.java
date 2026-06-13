package com.drstrong.health.third.party.model.invoice.maycur.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 税务类型
 *
 * @author zzw@cnstrong.cn
 * @date 2023/9/08
 */
@Getter
@AllArgsConstructor
public enum MaycurInvoiceTaxTypeEnum {

    TAX_FREE("TAX_FREE", "免税"),
    NOT_TAXED("NOT_TAXED", "不征税"),
    NORMAL_ZERO_RATE_TAX("NORMAL_ZERO_RATE_TAX", "普通零税率");

    private String value;
    private String desc;

}
