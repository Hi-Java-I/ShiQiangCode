package com.naiterui.ehp.bs.recommend.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 推荐方修改枚举
 *
 * dr_medication_recom
 * is_modify` tinyint(2) DEFAULT '0' COMMENT '推荐方是否修改 0否 1是 2不记修改',
 *
 * @author lx
 * @date 2022/09/22
 */
@AllArgsConstructor
@Getter
public enum RecomModifyEnum {

    /**
     * 未修改
     */
    UN_MODIFY(0),

    /**
     * 修改
     */
    MODIFIED(1),

    /**
     * 不记修改
     */
    INVALID_MODIFY(2);

    private Integer value;
}
