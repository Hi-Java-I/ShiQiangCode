package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author Administrator
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ChooseStatusEnum {
    YES(1,"是"),

    NO(0,"否");

    private Integer code;
    private String value;
}
