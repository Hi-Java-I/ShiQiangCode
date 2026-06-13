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
public enum DoctorStatusEnum {
    TO_BE_REVIEWED(0, "待审核"),
    APPROVED(1, "已认证"),
    NO_PASS(2, "未通过"),
    APPLY_AGAIN(3, "再次申请认证"),
    NOT_SUBMITTED(4, "未提交资料"),
    NOT_PERFECT(5, "资料不完善"),
    ;

    private final Integer value;
    private final String description;

    DoctorStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static List<DoctorStatusEnum> getAll() {
        return Arrays.asList(DoctorStatusEnum.values());
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(DoctorStatusEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static List<DoctorStatusEnum> getByCertifiedStatus(int certifiedStatus) {
        return certifiedStatus == 1 ?
                Collections.singletonList(APPROVED) :
                Arrays.stream(values()).filter(e -> e != APPROVED).collect(Collectors.toList());
    }

    public Integer toCertifiedStatus() {
        return this == APPROVED ? 1 : 0;
    }

    public String toCertifiedStatusStr() {
        return this == APPROVED ? "已认证" : "未认证";
    }

    public static DoctorStatusEnum fromCode(Integer code) {
        return Arrays.stream(values())
                .filter(e -> e.getValue().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效状态码: " + code));
    }

}
