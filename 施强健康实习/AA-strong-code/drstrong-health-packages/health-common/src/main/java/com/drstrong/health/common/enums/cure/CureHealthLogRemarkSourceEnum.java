package com.drstrong.health.common.enums.cure;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *
 * @description CureHealthLogRemarkSourceEnum
 * @author xck
 * @since 2025/11/18
 */
@AllArgsConstructor
@Getter
public enum CureHealthLogRemarkSourceEnum {

    CREATE_CURE(0, "新建预约单"),
    CONFIRM_CURE(1, "确认预约单"),
    UPDATE_CURE(2, "修改预约单");

    private final Integer code;
    private final String desc;

}
