package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zth
 * @Date 2025/02/18/9:31
 */
@Getter
@AllArgsConstructor
public enum ConsultationEnum {
    Online_Consultation(1,"线上问诊"),
    Offline_Consultation(2,"线下就诊"),
    ;

    private final Integer code;
    private final String des;
}

