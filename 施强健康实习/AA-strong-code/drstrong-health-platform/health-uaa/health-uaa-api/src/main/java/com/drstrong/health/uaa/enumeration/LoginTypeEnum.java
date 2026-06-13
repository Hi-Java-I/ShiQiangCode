package com.drstrong.health.uaa.enumeration;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum LoginTypeEnum {
    MOBILE(1, "手机登录"),
    WECHAT(2, "微信登录"),
    PASSWORD(3, "密码登录"),
    INTERNAL(4, "内部登录"),
    ALIPAY(5, "支付宝登录");

    private final Integer value;
    private final String description;

    LoginTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(LoginTypeEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LoginTypeEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static LoginTypeEnum getLoginTypeEnumByValue(Integer value) {
        return Arrays.stream(LoginTypeEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst().orElse(null);
    }

    public static boolean isMobile(Integer value) {
        return Objects.equals(MOBILE.value, value);
    }

    public static boolean isWeChat(Integer value) {
        return Objects.equals(WECHAT.value, value);
    }

    public static boolean isPassword(Integer value) {
        return Objects.equals(PASSWORD.value, value);
    }

    public static boolean isInternal(Integer value) {
        return Objects.equals(INTERNAL.value, value);
    }
}
