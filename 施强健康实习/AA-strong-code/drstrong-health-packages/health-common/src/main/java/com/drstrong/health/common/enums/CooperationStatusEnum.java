package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;

import java.util.Arrays;
import java.util.Objects;

/**
 * 合作商状态：0-未启用，1-已启用
 * @author admin
 */
public enum CooperationStatusEnum {

    NO(0, "停用"),
    YES(1, "启用");

    private Integer code;
    private String msg;

    CooperationStatusEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据code获取枚举
     * @param code
     * @return
     */
    public static CooperationStatusEnum getTitleEnumByCode(int code) {
        CooperationStatusEnum[] totalEnums = CooperationStatusEnum.class.getEnumConstants();
        for (CooperationStatusEnum hospitalLevelEnum : totalEnums) {
            if (hospitalLevelEnum.getCode() == code) {
                return hospitalLevelEnum;
            }
        }
        return null;
    }

    public static String getMsgByCode(int code) {
        return Arrays.stream(CooperationStatusEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(CooperationStatusEnum::getMsg).orElse(CharSequenceUtil.EMPTY);
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
