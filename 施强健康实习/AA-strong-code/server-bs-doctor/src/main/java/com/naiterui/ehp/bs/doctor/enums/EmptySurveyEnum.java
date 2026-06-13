package com.naiterui.ehp.bs.doctor.enums;

import lombok.Getter;

import java.util.Arrays;

/**
 * @author zws
 * 空量表枚举
 */
@Getter
public enum EmptySurveyEnum {

    /**
     * 用药情况随访问卷
     */
    MEDICATION_SITUATION(16L, "用药情况随访问卷"),
    /**
     * 复诊情况随访问卷
     */
    FOLLOW_UP_SITUATION(17L, "复诊情况随访问卷"),
    /**
     * 患者疗效跟踪表
     */
    PATIENTS_WITH_CURATIVE_EFFECT(19L, "患者疗效跟踪表"),
    ;
    private final Long code;
    private final String des;

    EmptySurveyEnum(Long code, String des) {
        this.code = code;
        this.des = des;
    }

    /**
     * 空量表返回true，其他返回false
     * */
    public static boolean isEmptySurvey(Long code) {
        if (code == null) {
            return false;
        }
        return Arrays.stream(EmptySurveyEnum.values()).anyMatch(survey -> survey.getCode().equals(code));
    }
}
