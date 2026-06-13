package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@AllArgsConstructor
@Getter
public enum CooperationDoctorStatusEnums {
    NOT_SET(0,"未设置合作状态"),                    
    SET_FOR_COOPERATION(1,"设置为合作状态"),        
    COOPERATING(2,"已合作"),                
    SET_GOAL_AND_COOPERATING(3,"设置过合作目标且已经合作");

    private final Integer value;

    private final String desc;

    public static boolean isIntendCooperation(Integer value) {
        return Arrays.asList(SET_FOR_COOPERATION.getValue(), SET_GOAL_AND_COOPERATING.getValue()).contains(value);
    }

    public static boolean isCooperation(Integer value) {
        return Arrays.asList(COOPERATING.getValue(), SET_GOAL_AND_COOPERATING.getValue()).contains(value);
    }
}
