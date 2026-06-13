package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zth
 * @Date 2025/02/18/9:23
 */
@Getter
@AllArgsConstructor
public enum ReturnVisitEnum {

    Not_Revisited(0, "未复诊"),
    Visited_Again(1, "已复诊"),
    ;

    private final Integer code;
    private final String des;
}
