package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AiErrorRetryTypeEnum {

    PENDING_RETRY(0, "待重试"),
    IN_PROGRESS(1, "进行中"),
    FIXED(2, "已修复"),
    NO_NEED_FIX(3, "无需修复"),
    ;

    private final Integer type;

    private final String desc;

}
