package com.drstrong.health.common.enums;

/**
 * 和前端端交互的枚举类，为处方多状态合并枚举，非业务逻辑，其他场景下请勿使用
 */
public enum BdAccompanyRecomStatusEmun {
    //未购买 已购买 已取消 已作废
    UN_PURCHASED(0, "未购买"),
    ALL_PURCHASE(1, "已购买"),
    CANCELED(2, "已失效"),
    INVALID(3, "已作废")
    ;


    private final Integer code;
    private final String description;

    BdAccompanyRecomStatusEmun(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static String getDescription(Integer code) {
        for (BdAccompanyRecomStatusEmun value : values()) {
            if (value.getCode().equals(code)) {
                return value.getDescription();
            }
        }
        return null;
    }
}
