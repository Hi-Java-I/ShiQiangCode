package com.drstrong.health.common.enums;

import lombok.Getter;

@Getter
public enum RequireApplyProcessEnum {

    //续方流程状态 -1未提交申请 0提交申请 1医生开方 2购买处方
    UN_SUBMIT(-1, "未提交申请"),
    SUBMIT(0, "提交申请"),
    DOCTOR_PRESCRIPTION(1, "医生开方"),
    BUY_PRESCRIPTION(2, "购买处方"),
    EXCEPTION(3, "展示续方按钮(续方异常/医生待办处理未开方)"),
    CANCEL(4, "续方处方作废"),
    MANUAL_RENEWAL(5, "手动续方"),
    DEFAULT(6, "默认状态"),
    ;
    private final Integer code;
    private final String message;

    RequireApplyProcessEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static String getMessage(Integer code) {
        for (RequireApplyProcessEnum value : RequireApplyProcessEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getMessage();
            }
        }
        return null;
    }

}
