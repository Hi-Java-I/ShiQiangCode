package com.drstrong.health.cure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 问诊类型枚举
 */
@AllArgsConstructor
@Getter
public enum ConsultTypeEnum {
    /**
     * 问诊类型枚举
     */
    IMAGE_TEXT(0, "图文问诊", "图文咨询"),
    AUDIO_VIDEO(1, "视频问诊", "视频咨询"),
    PHONE_CONSULT(2, "电话问诊", "电话咨询"),
    ;

    private final Integer value;
    @Deprecated
    private final String desc;
    private final String newDesc;

    public static String getNewDescByValue(Integer value) {
        return Arrays.stream(ConsultTypeEnum.values())
                .filter(e -> e.getValue().equals(value))
                .map(ConsultTypeEnum::getNewDesc)
                .findFirst()
                .orElse("咨询");
    }
}
