package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: zsy
 * @Date: 2025/5/14 14:03
 */
@AllArgsConstructor
@Getter
public enum ActivityEventTraceEnum {


    OPEN_IM_MSG(1, "打开短信链接"),
    READ_POPULAR_SCIENCE(2, "查看科普")
    ;

    private final Integer value;
    private final String description;

}
