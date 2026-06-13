package com.drstrong.health.user.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 平台类型
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/18
 */
@Getter
public enum CompanyTypeEnum {

    SHI_QIANG(0, "SQ"),
    LIN_LONG_YUN(1, "LLY");

    private Integer code;
    private String value;

    CompanyTypeEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public static CompanyTypeEnum getByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
