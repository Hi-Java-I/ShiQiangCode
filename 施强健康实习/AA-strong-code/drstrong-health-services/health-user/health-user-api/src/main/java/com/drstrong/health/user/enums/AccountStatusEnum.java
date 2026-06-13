package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum AccountStatusEnum {
    DISABLE(0, "禁用"),
    ENABLE(1, "正常");

    private final Integer value;
    private final String description;

    AccountStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static AccountStatusEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static boolean isDisable(Integer value) {
        return Objects.equals(DISABLE.value, value);
    }

    public static boolean isEnable(Integer value) {
        return Objects.equals(ENABLE.value, value);
    }

    public static boolean isAssistantDisable(Integer value) {
        return Objects.equals(ENABLE.value, value);
    }
}
