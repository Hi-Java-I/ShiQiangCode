package com.drstrong.health.third.party.model.digitalmarketing.healthway.enums;

import lombok.Getter;

@Getter
public enum HealthWayStatusEnum {
    SUCCESS("10000",  "成功"),
    ACCOUNT_NOT_EXIST("-10000", "账号不存在"),
    INVALID_SIGNATURE("-100001", "表示签名校验失败"),
    STATE_ERROR("-200001", "表示状态字段state错误(验证不通过)")
    ;
    private final String code;

    private final String message;

    HealthWayStatusEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }
    public String getCode() {
        return code;
    }
    public String getMessage() {
        return message;
    }
    public static HealthWayStatusEnum getByCode(String code) {
        for (HealthWayStatusEnum healthWayStatusEnum : HealthWayStatusEnum.values()) {
            if (healthWayStatusEnum.getCode().equals(code)) {
                return healthWayStatusEnum;
            }
        }
        return null;
    }
}
