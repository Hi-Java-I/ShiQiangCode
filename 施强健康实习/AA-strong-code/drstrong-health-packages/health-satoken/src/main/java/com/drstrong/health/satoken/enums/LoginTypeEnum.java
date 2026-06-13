package com.drstrong.health.satoken.enums;


import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public enum LoginTypeEnum {
    PATIENT(1, "patient"),
    DOCTOR(2, "doctor"),
    // 原医助端 现称销售
    ASSISTANT(3, "assistant"),
    // 医助
    DOCTOR_ASSISTANT(4, "da"),
    COOPERATIVE_HOSPITAL(5, "ch"),
    CMS(6, "cms"),
    //医助辅助账号
    DOCTOR_HELPER(7, "doctor_helper"),
    //销售人员
    TREASURER(8, "treasurer"),;

    private final Integer value;
    private final String type;

    LoginTypeEnum(Integer value, String type) {
        this.value = value;
        this.type = type;
    }

    public Integer getValue() {
        return value;
    }

    public String getType() {
        return type;
    }

    public static boolean isPatient(String type) {
        return PATIENT.type.equalsIgnoreCase(type);
    }

    public static boolean isDoctor(String type) {
        return DOCTOR.type.equalsIgnoreCase(type);
    }

    public static boolean isAssistant(String type) {
        return ASSISTANT.type.equalsIgnoreCase(type);
    }

    public static LoginTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Long getLongValue() {
        return Long.parseLong(String.valueOf(this.value));
    }
}
