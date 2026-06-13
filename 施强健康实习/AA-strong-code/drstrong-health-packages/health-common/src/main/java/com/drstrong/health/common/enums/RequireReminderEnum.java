package com.drstrong.health.common.enums;


import lombok.Getter;

@Getter
public enum RequireReminderEnum {
    MEDICINE_SOON_TO_EXPIRE(1, "药品即将服完，请及时续方"),
    REQUIRE_REMINDER(2, "药品已服完，请及时续方"),
    REQUIRE_APPLY_SUBMIT(3, "续方申请已提交，待医生审核"),
    PRESCRIPTION_ISSUED(4, "处方已开具，请立即购买"),
    DOCTOR_COMMUNICATING(5, "医生正在与您沟通"),
    //医生点击已开方，已沟通患者
    DOCTOR_COMMUNICATED(6, "医生已开方"),
    DOCTOR_OPEN_PRESCRIPTION(7, "医生另开处方，取消当前续方申请"),
    NO_REQUIRE(8, "无需续方，取消续方申请"),
    REQUIRE_EXPIRE(9, "续方申请超过7天未处理"),
    HEALTH_PRESCRIPTION_ISSUED(10, "健康辅助方已开具，请立即购买"),
    PRESCRIPTION_ISSUED_HISTORY(11, "处方已开具"),
    PAUSE_MEDICINE(12, "医生暂停用药"),
    HEALTH_PRESCRIPTION_ISSUED_HISTORY(13, "健康辅助方已开具"),
    ;

    private final Integer code;
    private final String message;

    RequireReminderEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static String getMessageByCode(Integer code) {
        for (RequireReminderEnum value : RequireReminderEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getMessage();
            }
        }
        return null;
    }
}
