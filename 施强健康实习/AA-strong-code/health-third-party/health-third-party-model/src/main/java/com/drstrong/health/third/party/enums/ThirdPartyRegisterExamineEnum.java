package com.drstrong.health.third.party.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.DoctorStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/4/2 15:59
 * @ClassName: ThirdPartyRegisterExamineEnum
 * @Description : 三方注册审核枚举类
 */
@AllArgsConstructor
@Getter
public enum ThirdPartyRegisterExamineEnum {

    /**
     * 三方注册审核枚举类
     */
    NOT_REGISTER(0, "未注册"),

    REGISTER_SUCCESS_AND_EXAMINE_SUCCESS(1, "注册成功，审核通过"),

    REGISTER_SUBMIT_IN_EXAMINE(2, "注册成功，待审核"),

    REGISTER_SUBMIT_BUT_EXAMINE_FAIL(3, "注册成功，审核失败"),

    REGISTER_FAIL(4, "注册失败，不进入审核流程"),

    ;

    private final Integer value;

    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(ThirdPartyRegisterExamineEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static List<ThirdPartyRegisterExamineEnum> getByRegistrationStatus(int status) {
        switch (status) {
            case 1: return Collections.singletonList(REGISTER_SUCCESS_AND_EXAMINE_SUCCESS);
            case 0: return Arrays.asList(NOT_REGISTER, REGISTER_SUBMIT_IN_EXAMINE);
            case 2: return Arrays.asList(REGISTER_SUBMIT_BUT_EXAMINE_FAIL, REGISTER_FAIL);
            default: throw new IllegalArgumentException("无效状态码: " + status);
        }
    }

    public Integer toRegistrationStatus() {
        if (this == REGISTER_SUCCESS_AND_EXAMINE_SUCCESS) return 1;
        if (this == NOT_REGISTER || this == REGISTER_SUBMIT_IN_EXAMINE) return 0;
        return 2;
    }

    public String toRegistrationStatusStr() {
        switch (this) {
            case REGISTER_SUCCESS_AND_EXAMINE_SUCCESS: return "注册成功";
            case NOT_REGISTER:
            case REGISTER_SUBMIT_IN_EXAMINE: return "未注册";
            default: return "注册失败";
        }
    }

    public static ThirdPartyRegisterExamineEnum fromCode(Integer code) {
        return Arrays.stream(values())
                .filter(e -> e.getValue().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效状态码: " + code));
    }
}
