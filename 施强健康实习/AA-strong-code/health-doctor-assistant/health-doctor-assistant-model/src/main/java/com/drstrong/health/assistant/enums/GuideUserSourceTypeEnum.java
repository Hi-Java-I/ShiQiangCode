package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author huangpeng
 * @description GuideUserSourceTypeEnum
 * @since 2024/12/09
 */
@Getter
@AllArgsConstructor
public enum GuideUserSourceTypeEnum {

    OTHERS(0, "其他来源"),
    PARTNER_HOSPITAL(1, "合作医院"),
    PRODUCT_LOGISTICS_QR_CODE(2, "商品物流二维码"),
    SELF_SEARCH(3, "自行搜索");

    private Integer code;
    private String desc;
}
