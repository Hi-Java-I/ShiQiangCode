package com.naiterui.ehp.bs.cms.common.enums;

import cn.hutool.core.text.CharSequenceUtil;

import java.util.Arrays;
import java.util.Objects;

/**
 * 医生职称
 * @author admin
 */
public enum EducationEnum {

    NOTHING(1, "无"),
    EXPERTISE (2, "传统医学师承和确有专长"),
    POLYTECHNIC_SCHOOL (3, "中专"),
    SPECIALTY(4, "专科"),
    UNDERGRADUATE(5, "本科"),
    POSTGRADUATE (6, "硕士研究生"),
    DOCTORAL_CANDIDATE (7, "博士研究生"),
    UNKNOWN (8, "未知"),
    ;

    private int code;
    private String msg;

    EducationEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static String getMsgByCode(int code) {
        return Arrays.stream(EducationEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(EducationEnum::getMsg).orElse(CharSequenceUtil.EMPTY);
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
