package com.drstrong.health.common.enums;

/**
 * @author liuyi
 */

public enum BdAccompanySourceEnum {
    // 录入来源：1提前录入 2当日录入 3扫码录入 4确认复诊录入5预病历后置录入

    PRE_INPUT(1, "提前录入"),
    TODAY_INPUT(2, "当日录入"),
    SCAN_INPUT(3, "扫码录入"),
    CONFORM_VISIT_INPUT(4, "确认复诊录入"),
    ADVANCE_AFTER_INPUT(5, "预病历后置录入");

    private final Integer code;
    private final String desc;

    private BdAccompanySourceEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static String getDescByCode(Integer code) {
        for (BdAccompanySourceEnum item : BdAccompanySourceEnum.values()) {
            if (item.getCode().equals(code)) {
                return item.getDesc();
            }
        }
        return null;
    }
}
