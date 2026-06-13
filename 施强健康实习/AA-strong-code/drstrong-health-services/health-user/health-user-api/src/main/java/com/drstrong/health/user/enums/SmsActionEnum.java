package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

@Getter
@AllArgsConstructor
public enum SmsActionEnum {
    LOGIN(1, "登录"),
    CANCEL(2, "注销账号"),
    PHONE_BIND(3, "绑定手机"),
    READ_INCOME(4, "查询收入"),
    REGISTER_TCCC(5, "注册TCCC"),
    ;

    private final Integer value;
    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(SmsActionEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(SmsActionEnum::getDescription).orElse("");
    }

    public static boolean isLogin(Integer value) {
        return Objects.equals(LOGIN.value, value);
    }

    public static boolean isCancel(Integer value) {
        return Objects.equals(CANCEL.value, value);
    }

    public static boolean isPhoneBindChange(Integer value) {
        return Objects.equals(PHONE_BIND.value, value);
    }

    public static boolean isRegisterTccc(Integer value) {
        return Objects.equals(REGISTER_TCCC.value, value);
    }
}
