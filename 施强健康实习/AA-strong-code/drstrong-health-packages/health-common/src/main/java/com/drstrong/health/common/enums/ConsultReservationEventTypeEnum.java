package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ConsultReservationEventTypeEnum {
    //电话咨询
    PATIENT_TELEPHONE_CONSULTATION_APPLICATION(1, "电话咨询预约"),

    DOCTOR_CONFIRMS_PHONE_CONSULTATION(2, "医生确认电话咨询时间"),

    DOCTOR_ADJUSTS_CALL_TIME(3, "医生调整通话时间"),

    BD_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION(4, "BD协助医生确认电话咨询时间"),

    BD_ASSISTANT_DOCTOR_ADJUSTS_CALL_TIME(5, "BD协助医生调整通话时间"),

    DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION(6, "健管协助医生确认通话时间"),

    DOCTOR_ASSISTANT_DOCTOR_ADJUSTS_CALL_TIME(7, "健管协助医生调整通话时间"),

    DOCTOR_NO_CONFIRMS_PHONE_CONSULTATION(8, "医生暂未确认电话咨询"),

    DOCTOR_DID_NOT_MAKE_THE_PHONE_CALL_ON_TIME(9, "医生未准时拨打电话"),

    UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS(10, "超时未确认提醒患者"),

    NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT(11, "超时未通话提醒患者"),

    DOCTOR_NO_CONFIRMS_PHONE_CONSULTATION_BD_TODO(12, "医生暂未确认电话咨询BD待办"),

    PHONE_CONSULTATION_ENDED(25, "电话咨询结束"),

    // 视频咨询核
    PATIENT_VIDEO_CONSULTATION_APPLICATION(13, "视频咨询预约"),

    DOCTOR_CONFIRMS_VIDEO_CONSULTATION(14, "医生确认视频咨询时间"),

    DOCTOR_ADJUSTS_VIDEO_CALL_TIME(15, "医生调整视频通话时间"),

    BD_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION(16, "BD协助医生确认视频咨询时间"),

    BD_ASSISTANT_DOCTOR_ADJUSTS_VIDEO_CALL_TIME(17, "BD协助医生调整视频通话时间"),

    DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION(18, "健管协助医生确认视频通话时间"),

    DOCTOR_ASSISTANT_DOCTOR_ADJUSTS_VIDEO_CALL_TIME(19, "健管协助医生调整视频通话时间"),

    DOCTOR_NO_CONFIRMS_VIDEO_CONSULTATION(20, "医生暂未确认视频咨询"),

    DOCTOR_DID_NOT_MAKE_THE_VIDEO_CALL_ON_TIME(21, "医生未准时发起视频通话"),

    UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO(22, "视频咨询超时未确认提醒患者"),

    NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT(23, "视频咨询超时未通话提醒患者"),

    DOCTOR_NO_CONFIRMS_VIDEO_CONSULTATION_BD_TODO(24, "医生暂未确认视频咨询BD待办"),

    VIDEO_CONSULTATION_ENDED(26, "视频咨询结束");





    ;

    private final Integer value;

    private final String description;
}
