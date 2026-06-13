package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/12/20 14:55
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum HospitalCardTypeEnum {
    // 医院患者id
    PID(0, "PID"),
    CLINIC_CARD(1, "就诊卡"),
    IDENTIFICATION_NUMBER(2, "身份证"),
    PASSPORT_NUMBER(3, "护照"),
    ADMISSION_RECORD_NUMBER(4, "住院病案号"),
    ;

    private Integer code;

    private String name;

    public static String getNameByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(HospitalCardTypeEnum::getName).orElse(CharSequenceUtil.EMPTY);
    }
}