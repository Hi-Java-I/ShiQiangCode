package com.drstrong.health.user.enums;

import lombok.Getter;

@Getter
public enum ActivitySendRuleTypeEnum {

/*    sendType 发送类型
1，患者        天未推送相同量表；
2，用药周期大于等于
3， 用药周期大于等于        周
4， 两次用药间隔小于        天*/

    SEND_DAY(1, "患者N天未推送相同量表"),
    CYCLE_DAY(2, "用药周期大于等于N天"),
    CYCLE_WEEK(3, "用药周期大于等于周"),
    INTERVAL_DAY(4, "两次用药间隔小于"),
    ;


    private final Integer code;

    private final String description;

    ActivitySendRuleTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer code) {
        for (ActivitySendRuleTypeEnum statusEnum : ActivitySendRuleTypeEnum.values()) {
            if (statusEnum.getCode().equals(code)) {
                return statusEnum.getDescription();
            }
        }
        return null;
    }
}
