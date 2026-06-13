package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * 场景-主动服务智能体对应关系
 *
 * @author xck
 * @date 2025-10-16
 */
@Getter
public enum AiSceneActiveTriggerTypeEnum {

    /**
     * 患者私聊
     */
    HUIHUI_PRIVATE_CHAT_ISSUANCE("huihuiPrivateChat_issuance","患者私聊"),
    /**
     * 待购
     */
    TO_BE_PAY_ISSUANCE("prescription_issuance", "triggerService"),
    /**
     * 复诊跟踪
     */
    FOLLOWUP_TRACK_ISSUANCE("followupTrack_issuance", "followUpTracking"),
    /**
     * 复诊提醒
     */
    FOLLOWUP_REMINDER_ISSUANCE("followupReminder_issuance", "followUpReminder"),
    /**
     * 复诊日期-不同意
     */
    FOLLOWUP_DATE_DISAGREE_ISSUANCE("followupDateDisagree_issuance", "复诊日期-不同意"),
    /**
     * 复诊日期-未确认
     */
    FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE("followupDateUnConfirm_issuance", "unconfirmedDateActive"),
    /**
     * 填写诊断及复诊日期
     */
    SUPPLEMENT_MEDICAL_RECORD_ISSUANCE("supplementRecord_issuance", "supplementMedicalRecordActive"),
    ;



    private String code;
    private String triggerService;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTriggerService() {
        return triggerService;
    }

    public void setTriggerService(String getTriggerService) {
        this.triggerService = triggerService;
    }

    AiSceneActiveTriggerTypeEnum() {
    }

    AiSceneActiveTriggerTypeEnum(String code, String triggerService) {
        this.code = code;
        this.triggerService = triggerService;
    }

    public static AiSceneActiveTriggerTypeEnum getTypeEnumByCode(String code) {
        for (AiSceneActiveTriggerTypeEnum backlogType : AiSceneActiveTriggerTypeEnum.values()) {
            if (Objects.equals(code, backlogType.getCode())) {
                return backlogType;
            }
        }
        return null;
    }


    public static AiSceneActiveTriggerTypeEnum getTypeEnumByTriggerService(String triggerService) {
        for (AiSceneActiveTriggerTypeEnum backlogType : AiSceneActiveTriggerTypeEnum.values()) {
            if (backlogType.getTriggerService().equals(triggerService)) {
                return backlogType;
            }
        }
        return null;
    }
}
