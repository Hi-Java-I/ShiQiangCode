package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;

import java.util.Arrays;
import java.util.Objects;

/**
 * 操作类型
 * @author admin
 */
public enum OperateLogTypeEnum {

    SYSTEM_UPDATE(-1, "系统编辑"),
    SYSTEM(0, "系统新增"),
    INSERT(1, "新增"),
    UPDATE(2, "编辑"),
    DELETE(3, "删除"),
    USE(4, "使用"),
    UN_USE(5, "不使用"),
    AUDIT(6, "审核"),
    INSERT_IMPORT(7, "新增(导入)"),
    UPDATE_IMPORT(8, "编辑(导入)"),
    ;

    private int code;
    private String msg;

    OperateLogTypeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static String getMsgByCode(int code) {
        return Arrays.stream(OperateLogTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(OperateLogTypeEnum::getMsg).orElse(CharSequenceUtil.EMPTY);
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
