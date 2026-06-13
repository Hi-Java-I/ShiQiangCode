package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 心身临观项目事件类型枚举
 *
 * @version ：1.0.0
 * @date ：Created in 14:04 2025/3/12
 * @description ：心身临观项目事件类型枚举
 */
@Getter
@AllArgsConstructor
public enum MindBodyEventTypeEnum {

    MIND_BODY_PATIENT_BUY_PRESCRIPTION("mindBodyPatientBuyPrescription", "患者购买处方"),
    MIND_BODY_SUPPLEMENT("mindBodySupplement", "补充诊疗记录"),
    MIND_BODY_SIGN_RECOMMEND("mindBodySignRecommend", "签收处方"),
    MIND_BODY_SIGN_PATIENT_JOIN_GROUP("patientJoinGroup", "患者入组"),
    MIND_BODY_SIGN_PATIENT_SEND_TOW_SCALE("patientSendTwoScale", "患者发送2周量表"),
    MIND_BODY_SIGN_PATIENT_SEND_FOUR_SCALE("patientSendFourScale", "患者发送4周量表"),
    MIND_BODY_SIGN_PATIENT_SAVE_SEND_SCALE_RECORD("patientSaveSendScaleRecord", "保存2,4周量表"),
    MIND_BODY_SIGN_PATIENT_SEND_PHASE_SCALE("patientSendPhaseScale", "患者发送量表"),
    ;

    private final String eventType;
    private final String eventDesc;
}
