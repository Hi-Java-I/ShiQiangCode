package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum RequireFollowSendStatusEnum {
    WAIT_PUSH(0, "未推送"),
    IS_PUSHED(1, "已推送"),
    UN_PUSHED(2, "取消推送"),
    NOT_NEED_FOLLOW(3, "无需跟踪")
    ;

    private final Integer value;
    private final String description;

    RequireFollowSendStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(RequireFollowSendStatusEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(RequireFollowSendStatusEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
