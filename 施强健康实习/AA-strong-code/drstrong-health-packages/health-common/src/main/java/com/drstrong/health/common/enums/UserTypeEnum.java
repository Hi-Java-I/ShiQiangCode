package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum UserTypeEnum {
    PATIENT(0, "患者"),
    DOCTOR(1, "医生"),
    ASSISTANT(6, "BD"),
    DOCTOR_ASSISTANT(7, "医生助手"),
    DOCTOR_HELPER(8, "辅助医生"),
    TREASURER(9, "财务人员");

    private final Integer value;
    private final String description;

    UserTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static boolean isPatient(Integer value) {
        return Objects.equals(PATIENT.value, value);
    }

    public static boolean isDoctor(Integer value) {
        return Objects.equals(DOCTOR.value, value);
    }

    public static boolean isPatient(String value) {
        return String.valueOf(PATIENT.value).equalsIgnoreCase(value);
    }

    public static boolean isDoctor(String value) {
        return String.valueOf(DOCTOR.value).equalsIgnoreCase(value);
    }

    public static boolean isDoctorAssistant(Integer value) {
        return Objects.equals(DOCTOR_ASSISTANT.value, value);
    }

    public static boolean isDoctorAssistant(String value) {
        return String.valueOf(DOCTOR_ASSISTANT.value).equalsIgnoreCase(value);
    }

    public static boolean isAssistant(Integer value) {
        return Objects.equals(ASSISTANT.value, value);
    }

    public static boolean isDoctorHelper(Integer value) {
        return Objects.equals(DOCTOR_HELPER.value, value);
    }
    public static boolean isTreasurer(Integer value) {
        return Objects.equals(TREASURER.value, value);
    }

    public static UserTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static AccountTypeEnum transUserTypeToAccountType(UserTypeEnum userType) {
        switch (userType) {
            case PATIENT:
                return AccountTypeEnum.PATIENT;
            case DOCTOR:
                return AccountTypeEnum.DOCTOR;
            case ASSISTANT:
                return AccountTypeEnum.ASSISTANT;
            case DOCTOR_ASSISTANT:
                return AccountTypeEnum.DOCTOR_ASSISTANT;
            case DOCTOR_HELPER:
                return AccountTypeEnum.DOCTOR_HELPER;
            case TREASURER:
                return AccountTypeEnum.TREASURER;
            default:
                return null;
        }
    }

    public Long getLongValue() {
        return Long.parseLong(String.valueOf(this.value));
    }
}
