package com.drstrong.health.user.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 10:15
 */
@Getter
@AllArgsConstructor
public enum FaceSceneSwitchEnum {
    RECORD(1, "医生认证备案"),
    SIGN_CONTRACT(2, "签署合同"),
    ;

    private final Integer value;
    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(FaceSceneSwitchEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(FaceSceneSwitchEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static boolean isRecord(Integer value) {
        return FaceSceneSwitchEnum.RECORD.value.equals(value);
    }

    public static boolean isSignContract(Integer value) {
        return FaceSceneSwitchEnum.SIGN_CONTRACT.value.equals(value);
    }

}
