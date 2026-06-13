package com.drstrong.health.common.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public enum AdSubTaskRecordConditionStatusEnum {
    ORIGINAL_STATE("0-0", "确认知晓、修改复诊日期"),
    KNOW_UN_EDIT("1-0", "确认知晓，未修改复诊日期"),
    UN_KNOW_EDIT("0-1", "修改复诊日期");

    private final String value;
    private final String description;

    AdSubTaskRecordConditionStatusEnum(String value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(String value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(AdSubTaskRecordConditionStatusEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public String getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

}
