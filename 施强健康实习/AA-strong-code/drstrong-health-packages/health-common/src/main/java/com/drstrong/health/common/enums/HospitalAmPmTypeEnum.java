package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/12/9 11:08
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum HospitalAmPmTypeEnum {

    AM(0, "上午"),
    PM(1, "下午"),
    FULL_DAY(2, "全天");

    private Integer code;

    private String name;

    public static String getNameByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(HospitalAmPmTypeEnum::getName).orElse(CharSequenceUtil.EMPTY);
    }
}
