package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全病程事件类型枚举
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:04 2025/2/5
 * @description ：全病程事件类型枚举
 */
@Getter
@AllArgsConstructor
public enum FullProcessEventTypeEnum {

    DELIVERY_SIGN("deliverySign", "物流签收"),
    WAIT_RECEIVE_CONSULT_START("waitReceiveConsultStart","患者发起问诊"),
    BD_CONFIRM_NOTIFY_DOCTOR("bdConfirmNotifyDoctor","BD点击确认通知医生"),
    ACCEPT_RECEIVE_CONSULT("acceptReceiveConsult","医生接受问诊"),
    REJECT_RECEIVE_CONSULT("rejectReceiveConsult","医生拒绝问诊"),
    BD_DOCTOR_PRIVATE_CHAT("bdDoctorPrivateChat","bd医生私聊群私聊"),
    BD_VIRTUAL_PHONE_DOCTOR("bdVirtualPhoneDoctor","BD虚拟电话联系医生"),
    ACCEPT_CONSULT_TIME_OUT("acceptConsultTimeout","问诊超时自动取消"),
    DOCTOR_NEW_PRESCRIPTION("doctorNewPrescription","医生开方"),
    PATIENT_BUY_PRESCRIPTION("patientBuyPrescription","患者购买处方"),
    INVALID_RECOMMEND("doctorInvalidRecommend","作废处方"),
    HOSPITAL_FOLLOW_UP_CREATE("hospitalFollowUpCreate","随访任务工单"),


//    BD_RECEIVE_CONSULT_WORK_ORDER("bdReceiveConsultWorkOrder","创建BD待接诊工单"),
//    DA_RECEIVE_CONSULT_WORK_ORDER("daReceiveConsultWorkOrder","创建健管待接诊工单"),
    ;

    private final String eventType;
    private final String eventDesc;
}
