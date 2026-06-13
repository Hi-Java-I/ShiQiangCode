package com.drstrong.health.cure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 排班停诊状态枚举
 */

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum IsOpenFlagEnum {

    CLOSE("0","停诊"),
    OPEN("1","开放"),
    ;

    private String value;
    private String desc;

}
