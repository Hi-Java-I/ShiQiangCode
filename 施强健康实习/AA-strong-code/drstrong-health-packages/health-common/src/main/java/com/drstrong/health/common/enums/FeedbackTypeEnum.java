package com.drstrong.health.common.enums;

public enum FeedbackTypeEnum {

    FUNCTION_SUGGESTION(1, "功能建议"),
    CRASH_OR_STUCK(2, "闪退卡顿"),
    OTHER(3, "其他");
    private final Integer code;
    private final String message;

    FeedbackTypeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
    public static String getMessageByCode(Integer code) {
        for (FeedbackTypeEnum value : FeedbackTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getMessage();
            }
        }
        return null;
    }
}
