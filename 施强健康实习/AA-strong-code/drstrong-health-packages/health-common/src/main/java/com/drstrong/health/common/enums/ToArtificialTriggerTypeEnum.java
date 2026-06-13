package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ToArtificialTriggerTypeEnum {

    CLICK(1, "点击转人工"),

    CHAT(2, "聊天转人工");

    private final Integer type;

    private final String desc;

}
