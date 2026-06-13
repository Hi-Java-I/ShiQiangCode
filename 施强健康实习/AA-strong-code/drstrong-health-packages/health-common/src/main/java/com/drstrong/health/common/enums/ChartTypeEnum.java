package com.drstrong.health.common.enums;

/**
 * 聊天类型
 * users:单聊
 * chatgroups:群聊
 * chatrooms:聊天室
 */
public enum ChartTypeEnum {

    USERS("users"),
    CHAT_GROUPS("chatgroups"),
    CHAT_ROOMS("chatrooms");
    private String value;
    ChartTypeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
