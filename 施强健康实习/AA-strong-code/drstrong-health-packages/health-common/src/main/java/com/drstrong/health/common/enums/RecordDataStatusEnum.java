package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 *
 * 医生备案资料状态枚举
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/12/14 16:21
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum RecordDataStatusEnum {
    NOT_SUBMITTED(0, "未提交"),
    TO_BE_REVIEWED(1, "待审核"),
    APPROVED(2, "审核通过"),
    NO_PASS(3, "审核不通过"),;

    private final Integer value;
    private final String description;

    RecordDataStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static List<RecordDataStatusEnum> getAll() {
        return Arrays.asList(RecordDataStatusEnum.values());
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(RecordDataStatusEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static Boolean existData(Integer code) {
        RecordDataStatusEnum[] recordDataStatusEnums = {TO_BE_REVIEWED, APPROVED, NO_PASS};
        return Arrays.stream(recordDataStatusEnums).anyMatch(recordDataStatusEnum -> recordDataStatusEnum.getValue().equals(code));
    }
}
