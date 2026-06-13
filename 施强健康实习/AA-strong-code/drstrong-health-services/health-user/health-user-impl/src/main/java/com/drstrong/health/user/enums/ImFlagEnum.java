package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ImFlagEnum {
    NO_SCENE(0, "非Im场景"),

    PASS_SCENE(1, "Im场景");

    Integer key;
    String desc;
}