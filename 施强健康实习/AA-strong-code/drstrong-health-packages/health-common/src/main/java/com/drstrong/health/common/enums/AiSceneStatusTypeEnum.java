package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AiSceneStatusTypeEnum {

    WAIT_START(0, "注册"),
    START(1, "启用"),
    PROCEED(2, "进行中"),
    END(3, "结束");

    private final Integer type;

    private final String desc;

}
