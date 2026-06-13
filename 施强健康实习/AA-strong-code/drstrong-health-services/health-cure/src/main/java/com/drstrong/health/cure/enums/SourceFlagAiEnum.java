package com.drstrong.health.cure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author chuangyin
 * @date 2025/10/31 10:58
 * @description 预约单表是否来源Ai枚举
 */
@Getter
@AllArgsConstructor
public enum SourceFlagAiEnum {

    IS_AI(1,"来源于AI"),
    IS_NO_AI(0,"不是来源于AI");


    private final Integer code;
    private final String name;
}
