package com.naiterui.ehp.bs.recommend.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

@AllArgsConstructor
@Getter
public enum PrescriptionStatusEnum {

    NOBUY(0, "NoBuy"),
    ALLBUY(1, "Buy"),
    CREATE_ORDER(2, "Buy"),
    NO_ALLBUY(3, "Buy"),
    CANCEL(4, "Cancel");


    private final Integer code;
    private final String description;

    public static String getDescriptionByCode(Integer code) {
        return Arrays.stream(PrescriptionStatusEnum.values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(PrescriptionStatusEnum::getDescription).orElse("");
    }

}
