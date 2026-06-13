package com.drstrong.health.common.enums;

/**
 * 待办类型：
 *
 * @author xushaohua
 * @date 2022-07-04
 */
public enum BacklogTypeEnum {

    /**
     * 待办走的对应的策略
     */
    CURE_RESERVE_DOCTOR(1, "BacklogCureReserveDoctor", "复诊预约待办"),
    DOCTOR_ACCEPT_CONSULT(2, "BacklogDoctorAcceptConsult", "医生待接诊待办"),
    PATIENT_APPLY_XUFANG(3, "BacklogPatientApplyXufang", "患者申请续方"),
    DOCTOR_BIND_BANK_CARD(4, "DoctorBindBankCard", "医生绑定银行卡"),
    DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT(5, "DoctorConfirmSettlementAgreement", "医生确认结算协议"),
    DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT(6, "DoctorConfirmRelativityCardAgreement", "医生确认亲属卡协议"),
    DOCTOR_TOMORROW_CURE(7, "BacklogDoctorTomorrowCure", "医生明日复诊待办"),
    PRESCRIPTION_AUDIT(8, "BacklogPrescriptionAudit", "协定方审核"),
    DOCTOR_FACIAL_RECOGNITION(9, "BacklogDoctorFacialRecognition", "医生人脸识别待办"),
    DOCTOR_TAX_UPDATE(10, "BacklogDoctorTaxUpdate", "税务相关合同更新"),
    THIRD_PARTY_HEALTH_TASK(11, "BacklogThirdPartyHealthTask", "三方回调待办"),
    LE_TAO_ACADEMY(12, "BacklogLeTaoAcademy", "乐桃学院-心身课堂待办-点播课考试提醒"),
    PRE_PRESCRIPTION_WAIT_AUDIT(14, "BacklogPrePrescriptionWaitAudit", "待预病历审核"),
    UNDER_CONSULTATION_WAIT_FOR_REPLY(15, "BacklogUnderConsultationWaitForReply", "问诊中待回复待办"),
    DOCTOR_TEAM_CONSULT(16, "BacklogDoctorTeamConsult", "医生团队医生接诊代办"),
    DOCTOR_SHARE_CASES(17, "BacklogDoctorShareCases", "医生分享案例代办"),
    LE_TAO_ACADEMY_CALLBACK_OVERDUE(18, "leTaoAcademyCallBack", "乐桃学院-心身课堂待办-点播课过期提醒"),
    PHONE_CONSULTATION_WAIT_AUDIT(19, "BacklogPhoneConsultationWaitAudit", "电话咨询待确认待办"),
    VIDEO_CONSULTATION_WAIT_AUDIT(20, "BacklogVideoConsultationWaitAudit", "视频咨询待确认待办"),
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

    BacklogTypeEnum() {
    }

    BacklogTypeEnum(int value, String name, String desc) {
        this.value = value;
        this.name = name;
        this.desc = desc;
    }

    public static BacklogTypeEnum getBacklogTypeEnumByValue(int value) {
        for (BacklogTypeEnum backlogType : BacklogTypeEnum.values()) {
            if (value == backlogType.getValue()) {
                return backlogType;
            }
        }
        return null;
    }

    public static BacklogTypeEnum getBacklogTypeEnumByName(String name) {
        for (BacklogTypeEnum backlogType : BacklogTypeEnum.values()) {
            if (backlogType.getName().equals(name)) {
                return backlogType;
            }
        }
        return null;
    }
}
