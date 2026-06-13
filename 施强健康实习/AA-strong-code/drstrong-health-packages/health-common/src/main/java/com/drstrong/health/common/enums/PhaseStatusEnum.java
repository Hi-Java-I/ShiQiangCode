package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum PhaseStatusEnum {
    TO_BE_SEND(0, "待发送"),
    HAS_SEND(1, "已发送"),
    COMPLETED(2, "已完成"),
    ;

    private final Integer value;
    private final String description;

    PhaseStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }


}
