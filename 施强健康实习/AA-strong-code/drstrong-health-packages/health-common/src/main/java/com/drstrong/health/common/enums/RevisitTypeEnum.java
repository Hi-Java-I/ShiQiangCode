package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * 复诊方式类型
 * @author zkp
 * @date 2023/03/16
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum RevisitTypeEnum {

    ONLINE(1, "线上问诊"),
    OFFLINE(2, "门诊就诊"),
    ;

    private Integer code;

    private String value;

    public static String getValueByCode(Integer code) {
        return Arrays.stream(RevisitTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(RevisitTypeEnum::getValue).orElse(CharSequenceUtil.EMPTY);
    }

}
