package com.drstrong.health.user.enums;

public enum ActivityProjectTypeEnum {
    DEFAULT(0, "默认项目"),
    DIGITAL_MARKETING(1, "数字营销");

    private final Integer code;
    private final String description;

    ActivityProjectTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
