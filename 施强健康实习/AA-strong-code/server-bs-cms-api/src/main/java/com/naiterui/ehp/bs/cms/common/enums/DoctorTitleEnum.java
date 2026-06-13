package com.naiterui.ehp.bs.cms.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import com.google.common.collect.Lists;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 医生职称
 * @author admin
 */
public enum DoctorTitleEnum {

    DEPUTY_CHIEF_PHYSICIAN(1, "副主任医师"),
    CHIEF_PHYSICIAN (2, "主任医师"),
    ATTENDING_DOCTOR (3, "主治医师"),
    RESIDENT_DOCTOR(4, "住院医师"),

    DEPUTY_CHIEF_PHYSICIAN_TEMPORARY(11, "副主任医师-临时"),
    CHIEF_PHYSICIAN_TEMPORARY (21, "主任医师-临时"),
    ;

    private int code;
    private String msg;

    DoctorTitleEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据code获取枚举
     * @param code
     * @return
     */
    public static DoctorTitleEnum getTitleEnumByCode(int code) {
        DoctorTitleEnum[] totalEnums = DoctorTitleEnum.class.getEnumConstants();
        for (DoctorTitleEnum hospitalLevelEnum : totalEnums) {
            if (hospitalLevelEnum.getCode() == code) {
                return hospitalLevelEnum;
            }
        }
        return null;
    }

    public static List<Integer> getTemporaryTitle(){
        return Lists.newArrayList(DEPUTY_CHIEF_PHYSICIAN.getCode(),CHIEF_PHYSICIAN.getCode());
    }

    public static String getMsgByCode(int code) {
        return Arrays.stream(DoctorTitleEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(DoctorTitleEnum::getMsg).orElse(CharSequenceUtil.EMPTY);
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
