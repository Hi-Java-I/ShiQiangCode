package com.drstrong.health.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 待办类型：
 *
 * @author xushaohua
 * @date 2022-07-04
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum BacklogBusinessTypeEnum {

    @Deprecated
    DOCTOR_CURE_RESERVE(0, "doctorCureReserve", "医生预约挂号"),
    PATIENT_APPLY_XUFANG(1, "patientApplyXufang", "复诊续方待确认"),
    DOCTOR_ACCEPT_CONSULT(2, "doctorAcceptConsult", "图文咨询待回复"),
    DOCTOR_BIND_BANK_CARD(3, "doctorBindBankCard", "银行卡待绑定"),
    @Deprecated
    DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT(4, "doctorConfirmSettlementAgreement", "医生确认结算协议"),
    DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT(5, "DoctorConfirmRelativityCardAgreement", "待签署亲属卡授权协议"),
    DOCTOR_TOMORROW_CURE(6, "doctorTomorrowCure", "明日复诊提醒"),
    DOCTOR_FACIAL_RECOGNITION(7, "doctorFacialRecognition", "税务注册待完成企业绑定"),
    PRESCRIPTION_AUDIT(8, "prescriptionAudit", "协定方审核"),
    DOCTOR_TAX_UPDATE(9, "doctorTaxUpdate", "税务相关合同更新"),
    HEALTH_WAY_THIRD_PARTY_HEALTH_TASK(10, "healthWayThirdPartyHealthTask", "健康之路三方回调"),
    HUI_YI_DAO_THIRD_PARTY_HEALTH_TASK(11, "huiYiDaoThirdPartyHealthTask", "慧医道三方回调"),
    LE_TAO_ACADEMY_CALLBACK(12, "leTaoAcademyCallBack", "乐桃学院回调-点播课考试提醒"),
    UNDER_CONSULTATION_WAIT_FOR_REPLY(13, "underConsultationWaitForReply", "图文咨询待回复"),
    PRE_PRESCRIPTION_WAIT_AUDIT(14, "prePrescriptionWaitAudit", "预病历待确认"),
    DOCTOR_TEAM_CONSULT(15, "doctorTeamConsult", "图文问诊待接诊"),
    DOCTOR_SHARE_CASES(16, "doctorShareCases", "病例方案待审核"),
    LE_TAO_ACADEMY_CALLBACK_OVERDUE(18, "leTaoAcademyCallBack", "乐桃学院回调-点播课过期提醒"),
    PHONE_CONSULTATION_WAIT_AUDIT(19, "phoneConsultationWaitAudit", "电话咨询待接诊"),
    VIDEO_CONSULTATION_WAIT_AUDIT(20, "videoConsultationWaitAudit", "视频咨询待接诊"),
    ;

    private int value;
    private String name;
    private String desc;

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    BacklogBusinessTypeEnum() {
    }

    BacklogBusinessTypeEnum(int value, String name, String desc) {
        this.value = value;
        this.name = name;
        this.desc = desc;
    }

    public static BacklogBusinessTypeEnum getBacklogBusinessTypeByValue(int value) {
        for (BacklogBusinessTypeEnum backlogBusinessType : BacklogBusinessTypeEnum.values()) {
            if (value == backlogBusinessType.getValue()) {
                return backlogBusinessType;
            }
        }
        return null;
    }

    public static BacklogBusinessTypeEnum getBacklogBusinessTypeByName(String name) {
        for (BacklogBusinessTypeEnum backlogBusinessType : BacklogBusinessTypeEnum.values()) {
            if (backlogBusinessType.getName().equals(name)) {
                return backlogBusinessType;
            }
        }
        return null;
    }
}
