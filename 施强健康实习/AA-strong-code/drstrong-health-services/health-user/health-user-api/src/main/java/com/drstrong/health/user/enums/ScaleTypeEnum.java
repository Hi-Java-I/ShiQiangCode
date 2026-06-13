package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 量表新旧枚举
 * @author wuheng
 */

@Getter
public enum ScaleTypeEnum {
    NEW(1, "新"),
    OLD(2, "旧");

    private Integer value;
    private String description;

    ScaleTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static ScaleTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static boolean isNew(Integer value) {
        return Objects.equals(NEW.value, value);
    }

    public static boolean isOld(Integer value) {
        return Objects.equals(OLD.value, value);
    }

}
