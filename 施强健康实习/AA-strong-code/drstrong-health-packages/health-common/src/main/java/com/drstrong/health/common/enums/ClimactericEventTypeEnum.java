package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 更年期临观项目事件类型枚举
 *
 * @version ：1.0.0
 * @date ：Created in 14:04 2025/5/12
 * @description ：更年期临观项目事件类型枚举
 */
@Getter
@AllArgsConstructor
public enum ClimactericEventTypeEnum {

    CLIMACTERIC_ACCEPT_CONSULT_START("climactericAcceptConsultStart", "问诊开始埋点"),
    CLIMACTERIC_BIND_DOCTOR_TYPE("climactericBindDoctorType","扫码、绑定渠道埋点")
    ;

    private final String eventType;
    private final String eventDesc;
}
