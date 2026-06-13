package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Collectors;

@Getter
public enum ImAdminEnum {

    EM_ADMIN("stronghealthadmin", "施强环信管理员账号"),
    EM_ADMIN_BIGCASE("strongHealthAdmin", "施强环信管理员账号"),

    EM_SYSTEM_ADMIN("admin", "环信管理员默认账号"),

    EM_DOCTOR_ASSISTANT_ADMIN("zDaAdmin", "环信医助管理员账号"),
    EM_DOCTOR_ASSISTANT_ADMIN_LOWERCASE("zdaadmin", "环信医助管理员账号"),

    AI_ASSISTANT_ADMIN("aiassistantadmin", "智能助手管理员账号"),

    AI_ASSISTANT("aiassistant", "智能助手账号");


    private final String value;
    private final String description;

    ImAdminEnum(String value, String description) {
        this.value = value;
        this.description = description;
    }

    public static boolean isEmAdmin(String value) {
        return Objects.equals(EM_ADMIN.value, value);
    }

    public static boolean isEmSystemAdmin(String value) {
        return Objects.equals(EM_SYSTEM_ADMIN.value, value);
    }

    public static boolean isEmDoctorAssistantAdmin(String value) {
        if (null == value) {
            return false;
        }
        return value.equalsIgnoreCase(EM_DOCTOR_ASSISTANT_ADMIN.value);
    }

    public static ImAdminEnum getByValue(String value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static String getDescriptionByValue(String value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(ImAdminEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static List<String> getAllValue() {
        return Arrays.stream(values()).map(ImAdminEnum::getValue).collect(Collectors.toList());
    }

    public static boolean isImAdmin(String value) {
        if (null == value) {
            return false;
        }
        for (ImAdminEnum adminEnum : ImAdminEnum.values()) {
            if (value.equalsIgnoreCase(adminEnum.getValue())) {
                return true;
            }
        }
        return false;
    }

}
