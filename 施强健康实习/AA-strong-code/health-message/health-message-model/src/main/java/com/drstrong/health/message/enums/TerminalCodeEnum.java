package com.drstrong.health.message.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 终端code
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/2
 */
@Getter
public enum TerminalCodeEnum {

    DOCTOR("healthDoctorApp", "施强健康医生端"),
    ASSISTANT("healthAssistantApp", "施强健康医助端"),
    ;

    private final String code;
    private final String description;

    TerminalCodeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return this.code;
    }

    public static TerminalCodeEnum getAppTypeEnumByType(String code) {
        return Arrays.stream(TerminalCodeEnum.values())
                .filter(terminalCodeEnum -> Objects.equals(terminalCodeEnum.getCode(), code))
                .findFirst().orElse(null);
    }
}
