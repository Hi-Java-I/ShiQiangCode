package com.naiterui.ehp.bs.cms.modules.active.enums;

import lombok.Getter;

/**
 * @author zws
 * 友盟月活跃参数枚举
 */

@Getter
public enum PeriodTypeEnum {
    APP_TIME_DAY("daily"),
    APP_TIME_WEEK("weekly"),
    APP_TIME_MONTH("monthly"),
    MINI_TIME_DAY("day"),
    MINI_TIME_MONTH("30day")
    ;
    private String periodType;

    PeriodTypeEnum(String periodType){
        this.periodType = periodType;
    }
}
