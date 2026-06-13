package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum MonthTypeEnum {

    THIS_MONTH(5, "本月"),
    LAST_MONTH(6, "上月"),
    ;

    private Integer code;
    private String value;
}
