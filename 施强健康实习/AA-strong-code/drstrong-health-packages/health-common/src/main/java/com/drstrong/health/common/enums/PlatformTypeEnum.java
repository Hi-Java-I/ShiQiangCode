package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum PlatformTypeEnum {
    APP(1, "APP"),
    WECHAT_APPLET(2, "微信小程序"),
    WECHAT_OFFICIAL_ACCOUNT_TONGLU(3, "微信公众号（桐庐）"),
    WECHAT_OFFICIAL_ACCOUNT_HAINAN(4, "微信公众号（海南）"),
    PC(5, "PC端");

    private final Integer value;
    private final String description;

    PlatformTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(PlatformTypeEnum.values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(PlatformTypeEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static boolean isApp(Integer value) {
        return Objects.equals(APP.value, value);
    }

    public static boolean isWeChatApplet(Integer value) {
        return Objects.equals(WECHAT_APPLET.value, value);
    }
}
