package com.drstrong.health.user.enums;

import lombok.Getter;

@Getter
public enum ActivityGroupRuleTypeEnum {



    EQUAL("equal", "诊断等于："),
    NO_EQUAL("noEqual", "诊断不等于："),
    INCLUDE("include", "诊断包含："),
    NO_INCLUDE("noInclude", "诊断不包含："),
    ;


    private final String code;

    private final String description;

    ActivityGroupRuleTypeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static String getDescriptionByValue(String code) {
        for (ActivityGroupRuleTypeEnum statusEnum : ActivityGroupRuleTypeEnum.values()) {
            if (statusEnum.getCode().equals(code)) {
                return statusEnum.getDescription();
            }
        }
        return null;
    }
}
