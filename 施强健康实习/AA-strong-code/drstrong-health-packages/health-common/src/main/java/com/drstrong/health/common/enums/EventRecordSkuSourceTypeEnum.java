package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * sku来源类型
 *
 * @author zhangzhenwu@cnstrong.cn
 * @date 2025/02/18
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum EventRecordSkuSourceTypeEnum {

    MANUALLY_ADD(1, "手动添加"),
    RECOMMEND_PRESCRIPTION(4, "推荐处方"),
    COMBINATION_PRESCRIPTION(5, "组合方"),
    VIRTUAL_COMBINATION_PRESCRIPTION(6, "虚拟组合方"),
    ;

    private Integer code;
    private String desc;
}
