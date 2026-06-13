package com.drstrong.health.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

@AllArgsConstructor
@Getter
public enum PrescriptionStatusEnum {

    /**
     *
     */
    NO_BUY(0, "未购"),
    ALL_BUY(1, "已购"),
    CREATE_ORDER(2, "已下单未支付");


    private final Integer code;
    private final String description;

    public static String getDescriptionByCode(Integer code) {
        return Arrays.stream(PrescriptionStatusEnum.values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(PrescriptionStatusEnum::getDescription).orElse("");
    }

}
