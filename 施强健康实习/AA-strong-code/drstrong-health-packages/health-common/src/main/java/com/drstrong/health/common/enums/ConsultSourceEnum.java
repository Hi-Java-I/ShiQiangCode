package com.drstrong.health.common.enums;

import lombok.Getter;

@Getter
public enum ConsultSourceEnum {

    /**
     * 问诊来源枚举值
     */
    ONLINE_CONSULTATION(0, "在线问诊", "图文咨询"),
    RESERVATION_REGISTER(1, "预约挂号", "复诊预约"),
    /**
     * 绑定项目医生团队-医生发起免费问诊
     */
    DOCTOR_TEAM_CONSULT(2, "项目问卷咨询（医生团队）", "项目问卷咨询（医生团队）"),
    /**
     * 绑定项目医生-患者发起免费问诊
     */
    PROJECT_BIND_CONSULT(3, "项目问卷咨询（医生个人）", "项目问卷咨询（医生个人）"),
    DOCTOR_ACTIVE_PRESCRIPTION(6, "医生主动续方", "续方(医生)"),
    PATIENT_APPLY_PRESCRIPTION(7, "患者申请续方", "续方(患者)"),
    ADVANCE_MEDICAL_RECORD(8, "预病历", "预病历"),
    INTELLIGENT_PRESCRIPTION(9, "智能处方", "智能处方"),
    PATIENT_AUTO_RENEWAL(10, "患者自动续方", "自动续方(患者)"),
    NEW_PRESCRIPTION(11, "新建处方", "新建处方"),
    PHONE_CONSULTATION(12, "电话咨询", "电话咨询"),
    VIDEO_CONSULTATION(13, "视频咨询", "视频咨询"),

    ;

    private final Integer value;
    private final String description;
    private final String cmsDesc;

    ConsultSourceEnum(Integer value, String description, String cmsDesc) {
        this.value = value;
        this.description = description;
        this.cmsDesc = cmsDesc;
    }

    public static String getCmsDescByValue(Integer value) {
        for (ConsultSourceEnum payStatus : ConsultSourceEnum.values()) {
            if (value.equals(payStatus.getValue())) {
                return payStatus.getCmsDesc();
            }
        }
        return null;
    }
}
