package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/10/15 10:10
 * @ClassName: ScaleCenterFillSourceEnum
 * @Description : 量表中心填写来源枚举
 */
@AllArgsConstructor
@Getter
public enum ScaleCenterFillSourceEnum {

    /**
     * 量表中心填写来源枚举
     */

    APPLICATION(1, "量表测评应用"),

    IM_CARD(2, "IM卡片")

    ;

    private final Integer code;

    private final String message;
}
