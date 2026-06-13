package com.drstrong.health.common.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * im群类型
 */
public enum ImGroupTypeEnum {

    /**
     * 医患群
     */
    DOCTOR_PATIENT_GROUP(0),
    /**
     * 医生团队群
     */
    DOCTOR_TEAM_GROUP(1),
    /**
     * 医助患者私聊群
     */
    PATIENT_PRIVATE_GROUP(2),
    /**
     * 患者导诊导医群
     */
    PATIENT_MEDICAL_GUIDE_GROUP(3),

    /**
     * 医生私聊群
     */
    DOCTOR_PRIVATE_GROUP(4);


    private Integer value;

    ImGroupTypeEnum(Integer value) {
        this.value = value;
    }

    public static ImGroupTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return this.value;
    }
}
