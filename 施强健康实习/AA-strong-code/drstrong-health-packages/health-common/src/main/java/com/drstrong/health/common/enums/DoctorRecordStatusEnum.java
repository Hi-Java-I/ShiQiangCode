package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 *
 * 医生认证资料状态枚举
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/12/14 16:21
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum DoctorRecordStatusEnum {
    NOT(0, "未申请备案"),
    ING(1, "备案审核中"),
    SUCCESS(2, "备案成功"),
    FAIL(3, "备案失败"),
    REQUEST(4, "要求备案"),
    ;

    private final Integer value;
    private final String description;

    DoctorRecordStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static List<DoctorRecordStatusEnum> getAll() {
        return Arrays.asList(DoctorRecordStatusEnum.values());
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(DoctorRecordStatusEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static List<DoctorRecordStatusEnum> getByCertifiedStatus(int certifiedStatus) {
        return certifiedStatus == 1 ?
                Collections.singletonList(SUCCESS) :
                Arrays.stream(values()).filter(e -> e != SUCCESS).collect(Collectors.toList());
    }

    public Integer toCertifiedStatus() {
        return this == SUCCESS ? 1 : 0;
    }

    public String toCertifiedStatusStr() {
        return this == SUCCESS ? "已认证" : "未认证";
    }

    public static DoctorRecordStatusEnum fromCode(Integer code) {
        return Arrays.stream(values())
                .filter(e -> e.getValue().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效状态码: " + code));
    }

}
