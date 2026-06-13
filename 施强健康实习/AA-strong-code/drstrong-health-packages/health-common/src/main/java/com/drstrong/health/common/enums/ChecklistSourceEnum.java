package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * @author zws
 * 检查单来源
 */

@Getter
public enum ChecklistSourceEnum {
    /**
     * 医助推送
     */
    DOCTOR_ASSISTANT_SOURCE(1, "医助推送"),
    /**
     * 病历(处方)
     */
    CASE_HISTORY_SOURCE(2, "病历(处方)"),

    /**
     * BD推送
     */
    ASSISTANT_SOURCE(3, "BD推送"),

    /**
     * 医生推送
     */
    DOCTOR_SOURCE(4, "医生推送"),

    /**
     * 医生学生账号推送
     */
    DOCTOR_HELPER_SOURCE(5, "医生学生账号推送"),

    /**
     * 病情咨询上传
     */
    MEDICAL_CONSULTATION_UPLOAD(9, "病情咨询上传");

    /**
     * 来源：1.医助推送 2.病历(处方)
     */
    private final Integer code;
    private final String des;

    ChecklistSourceEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static boolean contains(Integer code) {
        return Arrays.stream(ChecklistSourceEnum.values())
                .anyMatch(value -> value.code.equals(code));
    }
}
