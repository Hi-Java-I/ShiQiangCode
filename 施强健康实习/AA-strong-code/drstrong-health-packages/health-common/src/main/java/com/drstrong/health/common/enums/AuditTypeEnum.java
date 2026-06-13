package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * 审核类型
 * @author gujiadi@cnstrong.cn
 * @date 2022/12/21
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum AuditTypeEnum {

    AUTH(1, "认证"),
    RECORD(2, "备案"),
    ;

    private Integer code;

    private String value;

    public static String getValueByCode(Integer code) {
        return Arrays.stream(AuditTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(AuditTypeEnum::getValue).orElse(CharSequenceUtil.EMPTY);
    }

    public static Boolean isAuth(Integer code) {
        return AUTH.code.equals(code);
    }

    public static Boolean isRecord(Integer record) {
        return RECORD.code.equals(record);
    }
}
