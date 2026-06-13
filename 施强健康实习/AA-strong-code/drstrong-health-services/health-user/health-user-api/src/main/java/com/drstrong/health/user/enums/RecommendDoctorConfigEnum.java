package com.drstrong.health.user.enums;

import lombok.Getter;

@Getter
public enum RecommendDoctorConfigEnum {
    SYSTEM_RECOMMEND(1, "系统推荐"),
    PATIENT_FIND(2, "患者查找");

    private final Integer code;
    private final String desc;

    RecommendDoctorConfigEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
