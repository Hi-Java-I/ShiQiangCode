package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/16
 * Time: 15:58
 * @author Administrator
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum CockpitStatEnum {

    COOPERATION_DOCTOR_DAY_MONTH(0,"合作医生模式日月累积动态"),

    COOPERATION_HOSPITAL_AND_DEPARTMENT_DAY_MONTH(1,"合作医院/科室模式日月累积动态"),

    COOPERATION_DEPARTMENT_AND_DAY_MONTH(2,"合作科室模式日月累积动态"),

    COOPERATION_HOSPITAL_DAY_MONTH(3,"合作医院模式-医院日月累积动态"),

    COOPERATION_HOSPITAL_DEPARTMENT_DAY_MONTH(4,"合作医院模式-科室日月累积动态");

    private Integer code;
    private String value;

    public static CockpitStatEnum getCockpitStatType(Integer statType) {
        for (CockpitStatEnum cockpitStatEnum : CockpitStatEnum.values()) {
            if (cockpitStatEnum.getCode().equals(statType)) {
                return cockpitStatEnum;
            }
        }
        return null;
    }
}
