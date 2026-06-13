package com.drstrong.health.message.tccc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 通话记录数据状态
 *
 * @author lx
 * @date 2023/2/1 13:45
 */
@Getter
@AllArgsConstructor
public enum CdrStatusEnum {
    NEW(0, "新建"),
    HAD_CALLBACK(1, "已回调");

    private final Integer value;
    private final String desc;

    public static CdrStatusEnum getByValue(Integer value){
        return Arrays.stream(values())
                .filter(x -> x.value.equals(value))
                .findFirst().orElse(null);
    }
}
