package com.naiterui.ehp.bs.cms.common.enums;

/**
 * 反馈类型来源枚举类
 */
public enum FeedbackEnum {

    // 1.功能建议;2.闪退卡顿;3.其他;
    FUNCTION(1, "功能建议"),
    CARSH (2, "闪退,卡顿"),
    ELSE(3, "其他");

    private int code;
    private String msg;

    FeedbackEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据code获取枚举
     * @param index
     * @return
     */
    public static FeedbackEnum getTitleEnumByCode(int index) {
        FeedbackEnum[] totalEnums = FeedbackEnum.class.getEnumConstants();
        for (FeedbackEnum sourceEnum : totalEnums) {
            if (sourceEnum.getCode() == index) {
                return sourceEnum;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
