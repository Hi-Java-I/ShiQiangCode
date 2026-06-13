package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 工单-ai场景码
 *
 * @author xck
 * @date 2025-10-16
 */
@Getter
public enum AiSceneCodeWorkOrderTypeEnum {

    /**
     * 待办走的对应的策略
     */
    HUIHUI_PRIVATE_CHAT_ISSUANCE(1,"huihuiPrivateChat_issuance","患者私聊"),
    TO_BE_PAY_ISSUANCE(5, "prescription_issuance", "待购工单"),
    FOLLOWUP_TRACK_ISSUANCE(22, "followupTrack_issuance", "复诊跟踪"),
    FOLLOWUP_REMINDER_ISSUANCE(33, "followupReminder_issuance", "复诊提醒"),
    FOLLOWUP_DATE_DISAGREE_ISSUANCE(24, "followupDateDisagree_issuance", "复诊日期-不同意"),
    FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE(25, "followupDateUnConfirm_issuance", "复诊日期-未确认"),
    SUPPLEMENT_MEDICAL_RECORD_ISSUANCE(26, "supplementRecord_issuance", "填写诊断及复诊日期"),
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

    AiSceneCodeWorkOrderTypeEnum() {
    }

    AiSceneCodeWorkOrderTypeEnum(int value, String name, String desc) {
        this.value = value;
        this.name = name;
        this.desc = desc;
    }

    public static AiSceneCodeWorkOrderTypeEnum getBacklogTypeEnumByValue(int value) {
        for (AiSceneCodeWorkOrderTypeEnum backlogType : AiSceneCodeWorkOrderTypeEnum.values()) {
            if (value == backlogType.getValue()) {
                return backlogType;
            }
        }
        return null;
    }

    public static AiSceneCodeWorkOrderTypeEnum getBacklogTypeEnumByName(String name) {
        for (AiSceneCodeWorkOrderTypeEnum backlogType : AiSceneCodeWorkOrderTypeEnum.values()) {
            if (backlogType.getName().equals(name)) {
                return backlogType;
            }
        }
        return null;
    }
}
