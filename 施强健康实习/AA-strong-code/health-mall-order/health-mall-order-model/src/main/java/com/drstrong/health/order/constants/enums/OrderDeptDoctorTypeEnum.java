package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/10 21:09
 */
@Getter
@AllArgsConstructor
public enum OrderDeptDoctorTypeEnum {
    ISSUER(0, "开具人"),
    PROPRIETOR(1, "权属人"),
    ;
    private Integer code;

    private String name;
}
