package com.drstrong.health.common.enums;

public enum RollBackDetailTypeEnum {

    PENDING_OVER_TIME(1, "10分钟未接收"),
    PENDING_OVER_THREE_TIME (2, "3次未处理"),
    DEAL_TO_REST (3, "休息"),
    DOING_OVER_THRESHOLD_VALUE(4, "超过100阈值"),
    DOING_OVER_TIME(5, "超时3小时"),
    DOING_SUSPEND_ROLLBACK(6, "挂起回滚"),
    DEAL_FORCE_REST(7, "凌晨强制休息");

    private Integer code;
    private String value;

    RollBackDetailTypeEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static String getValueByCode(Integer code) {
        for (RollBackDetailTypeEnum rollBackDetailTypeEnum : RollBackDetailTypeEnum.values()) {
            if (rollBackDetailTypeEnum.getCode().equals(code)) {
                return rollBackDetailTypeEnum.getValue();
            }
        }
        return "";
    }

    public static RollBackDetailTypeEnum getRollBackDetailTypeEnumByCode(Integer code) {
        for (RollBackDetailTypeEnum rollBackDetailTypeEnum : RollBackDetailTypeEnum.values()) {
            if (rollBackDetailTypeEnum.getCode().equals(code)) {
                return rollBackDetailTypeEnum;
            }
        }
        return null;
    }

}
