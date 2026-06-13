package com.drstrong.health.message.tccc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/12
 */
@Getter
@AllArgsConstructor
public enum BusinessTypeEnum {

    NOT(0, "无"),
    WORK_ORDER(1, "工单"),
    PHONE_CONSULTATION(2, "电话咨询");

    private final Integer value;
    private final String desc;

    public static BusinessTypeEnum getByValue(Integer value){
        return Arrays.stream(values())
                .filter(x -> x.value.equals(value))
                .findFirst().orElse(null);
    }
}
