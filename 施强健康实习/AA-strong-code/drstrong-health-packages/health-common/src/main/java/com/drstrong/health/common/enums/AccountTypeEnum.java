package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum AccountTypeEnum {
    SYSTEM(0, "系统"),
    PATIENT(1, "患者"),
    DOCTOR(2, "医生"),
    ASSISTANT(3, "BD"),
    DOCTOR_ASSISTANT(4, "健管"),
    COOPERATIVE_HOSPITAL(5, "合作医院"),
    CMS(6, "cms"),
    DOCTOR_HELPER(7, "医生学生"),
    TREASURER(8, "财务人员"),
    DOCTOR_TEAM(101, "医生团队"),
    INTELLIGENT_DOCTOR_ASSISTANT(102, "智能医助");

    private final Integer value;
    private final String description;

    AccountTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static boolean isSystem(Integer value) {
        return Objects.equals(SYSTEM.value, value);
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

    public static boolean isAssistant(Integer value) {
        return Objects.equals(ASSISTANT.value, value);
    }

    public static boolean isDoctorAssistant(Integer value) {
        return Objects.equals(DOCTOR_ASSISTANT.value, value);
    }

    public static boolean isCms(Integer value) {
        return Objects.equals(CMS.value, value);
    }

    public static boolean isDoctorHelper(Integer value) {
        return Objects.equals(DOCTOR_HELPER.value, value);
    }

    public static boolean isTreasurer(Integer value) {
        return Objects.equals(TREASURER.value, value);
    }

    public static boolean isDoctorTeam(Integer value) {
        return Objects.equals(DOCTOR_TEAM.value, value);
    }

    public static boolean isCooperativeHospital(Integer value) {
        return Objects.equals(COOPERATIVE_HOSPITAL.value, value);
    }

    public boolean isNeedEmAccount() {
        return !Objects.equals(COOPERATIVE_HOSPITAL.value, this.value);
    }

    public static AccountTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(AccountTypeEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static Boolean isAssistantType(Integer assistantType) {
        return Arrays.asList(ASSISTANT.value, DOCTOR_ASSISTANT.value).contains(assistantType);
    }


    public static String getPatientDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(x -> isAssistant(x.getValue()) ? DOCTOR_ASSISTANT.getDescription() : x.getDescription()).orElse(CharSequenceUtil.EMPTY);
    }

    public Long getLongValue() {
        return Long.parseLong(String.valueOf(this.value));
    }

    /**
     * 连接用户类型和名字
     */
    public static String getDesAndName(Integer role, String name) {
        AccountTypeEnum typeEnum = Arrays.stream(AccountTypeEnum.values()).filter(accountTypeEnum ->
                accountTypeEnum.value.equals(role)).findFirst().orElse(null);
        StringBuilder stringBuilder = new StringBuilder();
        if (typeEnum != null && StrUtil.isNotEmpty(name)) {
            String description = typeEnum.description;
            if(AccountTypeEnum.isDoctorAssistant(typeEnum.getValue())){
                description = "医助";
            }
            stringBuilder.append(description).append(SymbolEnum.DASH.getSymbol()).append(name);
        }
        return stringBuilder.toString();
    }

    /**
     * 获取用户类型缩写
     * @param role
     * @return
     */
    public static String getUserTypeAbbreviation(Integer role) {
        if (role.equals(AccountTypeEnum.PATIENT.value)) {
            return "P";
        } else if (role.equals(AccountTypeEnum.DOCTOR.value)) {
            return "D";
        } else if (role.equals(AccountTypeEnum.ASSISTANT.value)) {
            return "A";
        } else if (role.equals(AccountTypeEnum.DOCTOR_ASSISTANT.value)) {
            return "Z";
        } else if (role.equals(AccountTypeEnum.DOCTOR_HELPER.value)) {
            return "H";
        } else if (role.equals(AccountTypeEnum.TREASURER.value)) {
            return "T";
        } else {
            return StringUtils.EMPTY;
        }
    }

    public static UserTypeEnum getUserTypeByAccountType(Integer accountType) {
        if (accountType.equals(AccountTypeEnum.PATIENT.value)) {
            return UserTypeEnum.PATIENT;
        } else if (accountType.equals(AccountTypeEnum.DOCTOR.value)) {
            return UserTypeEnum.DOCTOR;
        } else if (accountType.equals(AccountTypeEnum.ASSISTANT.value)) {
            return UserTypeEnum.ASSISTANT;
        } else if (accountType.equals(AccountTypeEnum.DOCTOR_ASSISTANT.value)) {
            return UserTypeEnum.DOCTOR_ASSISTANT;
        } else if (accountType.equals(AccountTypeEnum.DOCTOR_HELPER.value)) {
            return UserTypeEnum.DOCTOR_HELPER;
        } else if (accountType.equals(AccountTypeEnum.TREASURER.value)) {
            return UserTypeEnum.TREASURER;
        } else {
            return null;
        }
    }

}
