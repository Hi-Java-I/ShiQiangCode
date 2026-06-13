package com.naiterui.ehp.bs.cms.common.enums;

import cn.hutool.core.text.CharSequenceUtil;

import java.util.Arrays;
import java.util.Objects;

/**
 * 医生职称
 * @author admin
 */
public enum DoctorTypeEnum {

    A(0, "A类"),
    B(1, "B类"),
    C(2, "C类"),
    ;

    private int code;
    private String msg;

    DoctorTypeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static String getMsgByCode(int code) {
        return Arrays.stream(DoctorTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(DoctorTypeEnum::getMsg).orElse(CharSequenceUtil.EMPTY);
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
