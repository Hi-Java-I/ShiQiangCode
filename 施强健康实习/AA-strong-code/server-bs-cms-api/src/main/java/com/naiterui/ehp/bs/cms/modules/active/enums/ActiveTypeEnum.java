package com.naiterui.ehp.bs.cms.modules.active.enums;

import lombok.Getter;

/**
 * @author admin
 * 定时器类型
 */

@Getter
public enum ActiveTypeEnum {

    DAY_ACTIVE(1, "日活"),
    MONTH_ACTIVE(2, "月活");

    private Integer code;
    private String msg;

    private ActiveTypeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static boolean isDayActive(Integer code) {
        return DAY_ACTIVE.code.equals(code);
    }
}
