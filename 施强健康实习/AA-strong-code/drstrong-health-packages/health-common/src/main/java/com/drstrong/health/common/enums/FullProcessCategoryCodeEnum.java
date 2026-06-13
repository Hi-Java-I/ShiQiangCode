package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全病程事件分类编码枚举
 *
 * @author ：xck
 * @version ：1.0.0
 * @date ：Created in 14:04 2025/2/5
 * @description ：全病程事件分类编码枚举
 */
@Getter
@AllArgsConstructor
public enum FullProcessCategoryCodeEnum {

    DEFAULT_CATEGORY_CODE(0, "default_category_code", "默认"),
    DIAGNOSIS_CATEGORY_CODE(1, "diagnosis_category_code", "诊疗业务"),
    SUPPLY_CHAIN_CATEGORY_CODE(2, "supply_chain_category_code", "供应链业务"),
    WORK_ORDER_CATEGORY_CODE(3, "work_order_category_code", "工单业务"),
    IM_CATEGORY_CODE(4, "im_category_code", "通知业务"),
    ;

    private final Integer categoryCodeType;
    private final String categoryCode;
    private final String categoryCodeDesc;
}
