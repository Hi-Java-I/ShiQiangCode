package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 环信用户类型和用户角色映射枚举
 */
@Getter
public enum EmUserTypeMapEnum {
    PATIENT(0, 1, "患者"),
    DOCTOR(1, 2, "医生"),
    ASSISTANT(6, 3, "BD"),
    DOCTOR_ASSISTANT(7, 4, "医生助手"),
    DOCTOR_HELPER(8, 7, "医生学生"),
    TREASURER(9, 8, "医生学生");

    private final Integer emUserType;
    private final Integer userType;
    private final String description;

    EmUserTypeMapEnum(Integer emUserType, Integer userType, String description) {
        this.emUserType = emUserType;
        this.userType = userType;
        this.description = description;
    }

    public static Integer getEmUserTypeByUserType(Integer userType) {
        return Arrays.stream(values())
                .filter(x -> Objects.equals(x.getUserType(), userType))
                .map(EmUserTypeMapEnum::getEmUserType)
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的数据！"));
    }

    public static Integer getUserTypeByEmUserType(Integer emUserType) {
        return Arrays.stream(values())
                .filter(x -> Objects.equals(x.getEmUserType(), emUserType))
                .map(EmUserTypeMapEnum::getUserType)
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的数据！"));
    }

    /**
     * 根据用户角色获取环信用户类型枚举
     * 服务端发送im消息时需要做转换
     *
     * @param userType 用户类型
     * @return {@link UserTypeEnum}
     */
    public static UserTypeEnum getUserTypeEnumByUserRole(Integer userType) {
        Integer emUserType = getEmUserTypeByUserType(userType);
        return UserTypeEnum.getByValue(emUserType);
    }
}
