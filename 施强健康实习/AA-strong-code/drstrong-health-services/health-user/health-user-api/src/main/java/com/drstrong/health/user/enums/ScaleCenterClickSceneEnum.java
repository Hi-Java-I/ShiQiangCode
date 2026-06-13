package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/10/23 14:17
 * @ClassName: ScaleCenterClickSceneEnum
 * @Description : 量表点击进入场景枚举
 */
@AllArgsConstructor
@Getter
public enum ScaleCenterClickSceneEnum {

    /**
     * 量表点击进入场景枚举
     */

    INTRODUCTION_PAGE(1, "介绍页"),

    DETAIL_PAGE(2, "详情页"),

    ;

    private final Integer value;

    private final String description;

    public static ScaleCenterClickSceneEnum getByValue(Integer value) {
        return Arrays.stream(values())
                .filter(x -> Objects.equals(x.getValue(), value))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
