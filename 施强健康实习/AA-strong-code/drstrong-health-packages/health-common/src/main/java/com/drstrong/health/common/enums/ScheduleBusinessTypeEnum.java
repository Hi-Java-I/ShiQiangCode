package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 日程业务类型：0预约挂号、1在线问诊
 */
@Getter
@AllArgsConstructor
public enum ScheduleBusinessTypeEnum {

    CURE_RESERVE(0,  "复诊预约"),
    ONLINE_CONSULT(1, "在线问诊"),
    SIGN(2, "签收日程"),
    NEW_OFFLINE_CONSULT(3,  "门诊就诊"),
    NEW_ONLINE_CONSULT(4,"线上问诊");

    private int value;

    /**
     * 日程标题
     */
    private String title;

}
