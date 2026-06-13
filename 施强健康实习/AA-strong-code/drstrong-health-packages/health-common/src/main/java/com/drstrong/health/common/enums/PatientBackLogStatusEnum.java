package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author huangpeng
 * @description PatientBackLogStatusEnum
 * @since 2025/8/1
 */
@Getter
@AllArgsConstructor
public enum PatientBackLogStatusEnum {

    BACKLOG_STATUS_TODO(0, "待处理"),

    BACKLOG_STATUS_DONE(1, "已完成"),

    BACKLOG_STATUS_EXPIRE(2, "已失效");

    private Integer value;
    private String name;

    public static PatientBackLogStatusEnum getEnumByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }
}
