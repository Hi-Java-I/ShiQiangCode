package com.naiterui.ehp.bs.cms.common.enums;

import cn.hutool.core.text.CharSequenceUtil;

import java.util.Arrays;
import java.util.Objects;

/**
 * 操作类型
 * @author admin
 */
public enum OperateTypeEnum {

    INSERT(1, "新增"),
    UPDATE(2, "编辑"),
    DELETE(3, "删除"),
    USE(4, "使用"),
    UN_USE(5, "不使用"),
    AUDIT(6, "审核"),
    ;

    private int code;
    private String msg;

    OperateTypeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static String getMsgByCode(int code) {
        return Arrays.stream(OperateTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(OperateTypeEnum::getMsg).orElse(CharSequenceUtil.EMPTY);
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
