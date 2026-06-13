package com.drstrong.health.common.enums;

public enum FeedbackSourceEnum {

    DOCTOR_APP(1, "医生APP"),
    PATIENT_WECHAT(2, "患者微信");

    private final Integer source;
    private final String message;

    FeedbackSourceEnum(Integer source, String message) {
        this.source = source;
        this.message = message;
    }
    public Integer getSource() {
        return source;
    }
    public String getMessage() {
        return message;
    }
    public static FeedbackSourceEnum getByCode(Integer code) {
        for (FeedbackSourceEnum value : FeedbackSourceEnum.values()) {
            if (value.getSource().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
