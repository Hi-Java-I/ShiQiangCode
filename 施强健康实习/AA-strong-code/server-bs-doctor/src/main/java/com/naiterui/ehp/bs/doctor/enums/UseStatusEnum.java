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
public enum UseStatusEnum {

    OPEN(1,"已启用"),

    CLOSE(0,"已停用");

    private Integer code;
    private String value;
}
