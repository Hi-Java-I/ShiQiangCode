package com.naiterui.ehp.bs.recommend.enums;

import java.util.Arrays;
import java.util.Objects;

/**
 * 治疗状态
 */
public enum PresCureStatusEnum {
    WAIT_ASSERT(0, "待判定", "待判定"),
    CURE_ING(1, "治疗中", "治疗中"),
    CURATIVE(2, "治愈", "治愈"),
    LOSS_TO_FOLLOW_UP(3, "失访", "失访"),
    CURE_INVALID(4, "无效","无效"),
    CURE_VALID(5, "有效","有效");
    private Integer code;
    private String value;
    private String display;

    PresCureStatusEnum(Integer code, String value, String display) {
        this.code = code;
        this.value = value;
        this.display = display;
    }

    public String getValue() {
        return this.value;
    }

    public Integer getCode() {
        return code;
    }

    public String getDisplay() {
        return display;
    }

    public static PresCureStatusEnum getPresCureStatusEnum(int value) {
        for (PresCureStatusEnum presCureStatusEnum : PresCureStatusEnum.values()) {
            if (value == presCureStatusEnum.getCode()) {
                return presCureStatusEnum;
            }
        }
        return null;
    }

    public static String getDisplayByCode(Integer code) {
        return Arrays.stream(PresCureStatusEnum.values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(PresCureStatusEnum::getDisplay).orElse("");
    }
}

