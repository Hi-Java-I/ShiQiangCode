package com.drstrong.health.common.enums;

public enum AITrackEnum {

    PUSH_TALKING(1, "推送话术", "AI推送话术"),
    PATIENT_READ_MESSAGE(2, "患者已读消息", "已达成触达患者"),
    SYSTEM_PUSH_SMS(3, "系统推送短信", "系统发送短信给患者"),
    CONFIRM_REVISIT_DATE(4, "患者确认复诊日期", "患者确认复诊日期"),
    CONFIRM_REVISIT_DATE_BY_AI(5, "AI确认复诊日期", "AI确认复诊日期"),
    MODIFY_REVISIT_DATE(6, "患者修改复诊日期", "患者修改复诊日期，修改为："),
    MODIFY_REVISIT_DATE_BY_AI(7, "AI修改复诊日期", "AI修改复诊日期，修改为："),
    AI_SUPPLEMENT_DIAGNOSIS(8, "AI补充诊疗记录", "AI协助完成提交补充记录"),
    DOCTOR_SUPPLEMENT_DIAGNOSIS(9, "医生补充诊疗记录", "医生补充诊疗记录"),
    PATIENT_SUPPLEMENT_DIAGNOSIS(10, "患者补充诊疗记录", "患者补充诊疗记录"),
    DA_SUPPLEMENT_DIAGNOSIS(11, "健管补充诊疗记录", "健管协助完成提交补充记录"),
    BD_SUPPLEMENT_DIAGNOSIS(12, "BD补充诊疗记录", "BD协助完成提交补充记录"),
    PATIENT_INITIATE_TRANSFER_ARTIFICIAL(13, "患者发起“转人工”", "患者发起“转人工”"),
    AI_CANNOT_HANDLE_TRANSFER_ARTIFICIAL(14, "AI无法处理“转人工”", "AI无法处理“转人工”：无法协助患者完成任务"),
    AI_CANNOT_HANDLE_TRANSFER_ARTIFICIAL_IMAGE(15, "AI无法处理-图片", "AI无法处理“转人工”：图片"),
    AI_CANNOT_HANDLE_TRANSFER_ARTIFICIAL_VOICE(16, "AI无法处理-语音", "AI无法处理“转人工”：语音"),
    ;


    private final Integer code;
    private final String value;
    private final String desc;

    AITrackEnum(Integer code, String value, String desc) {
        this.code = code;
        this.value = value;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    public static String getDescByCode(Integer code) {
        for (AITrackEnum value : AITrackEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getDesc();
            }
        }
        return null;
    }

    public static String getValueByCode(Integer code) {
        for (AITrackEnum value : AITrackEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getValue();
            }
        }
        return null;
    }

    public static Integer getCodeByValue(String value) {
        for (AITrackEnum value1 : AITrackEnum.values()) {
            if (value1.getValue().equals(value)) {
                return value1.getCode();
            }
        }
        return null;
    }

    public static AITrackEnum getByCode(Integer code) {
        for (AITrackEnum value : AITrackEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    public static AITrackEnum getByValue(String value) {
        for (AITrackEnum value1 : AITrackEnum.values()) {
            if (value1.getValue().equals(value)) {
                return value1;
            }
        }
        return null;
    }

    public static AITrackEnum getByDesc(String desc) {
        for (AITrackEnum value1 : AITrackEnum.values()) {
            if (value1.getDesc().equals(desc)) {
                return value1;
            }
        }
        return null;
    }
}
