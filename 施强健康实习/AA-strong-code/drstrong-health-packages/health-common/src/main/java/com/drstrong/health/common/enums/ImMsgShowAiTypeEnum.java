package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum ImMsgShowAiTypeEnum {

    PROCESSING_IN_PROGRESS(0, "处理中"),
    SHOW_AI_ICON(1, "显示AI icon"),
    NOT_SHOW_AI_ICON(2, "不显示AI icon");

    private final Integer value;
    private final String description;

    ImMsgShowAiTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static ImMsgShowAiTypeEnum getByValue(Integer value) {
        return Arrays.stream(values())
                .filter(x -> Objects.equals(x.getValue(), value))
                .findFirst().orElse(null);
    }
}
