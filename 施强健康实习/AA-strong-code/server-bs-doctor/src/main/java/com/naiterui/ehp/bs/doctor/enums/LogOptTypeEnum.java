package com.naiterui.ehp.bs.doctor.enums;

import cn.strong.common.enums.BaseCode;
import lombok.Getter;

/**
 * @author zhangwenshe
 * 合作医院操作日志类型
 */
@Getter
public enum LogOptTypeEnum implements BaseCode<Integer, String> {
    EDIT(0, "编辑"),
    PREVIEW(1, "预览"),
    ;

    LogOptTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    final Integer code;
    final String name;
}
