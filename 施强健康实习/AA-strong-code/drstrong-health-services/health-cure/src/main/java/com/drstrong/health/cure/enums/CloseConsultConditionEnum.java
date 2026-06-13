package com.drstrong.health.cure.enums;

/**
 * 关闭问诊场景
 */
public enum CloseConsultConditionEnum {
    /**
     * 24小时自动取消
     */
    AUTO_CANCELED_24H,
    /**
     * 医生手动取消
     */
    DOCTOR_CANCELED,
    /**
     * 24小时自动关闭
     */
    AUTO_FINISHED_24H,
    /**
     * 医生主动关闭
     */
    DOCTOR_FINISHED,
    /**
     * 患者手动取消
     */
    PATIENT_CANCELED

}
