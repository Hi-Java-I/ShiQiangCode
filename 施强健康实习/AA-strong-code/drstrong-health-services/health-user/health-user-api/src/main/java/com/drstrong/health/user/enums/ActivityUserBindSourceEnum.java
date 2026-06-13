package com.drstrong.health.user.enums;

public enum ActivityUserBindSourceEnum {
    MINI_APP_SCAN(1, "患者小程序扫码绑定"),
    CMS(2, "医生cms绑定"),
    PATIENT_BUY_TYPE(3, "处方购买类型入组"),
    SUPPLEMENT_TYPE(4, "补充诊疗记录入组"),
    BD_PRE_REGISTER_SCAN(5, "bd预注册扫码绑定"),
    ACCEPT_CONSULT_TYPE(6,"开始问诊入组"),
    SCAN_BINDING_DOCTOR(7,"扫个人码绑定渠道入组"),
    SCAN_PROJECT_BINDING_DOCTOR(8,"扫项目码绑定渠道入组"),
    NOTE_REACH(9,"短信触达入组")
    ;

    private Integer code;

    private String desc;

    ActivityUserBindSourceEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    public Integer getCode() {
        return code;
    }
    public String getDesc() {
        return desc;
    }

    public static String getDescByCode(Integer code) {
        for (ActivityUserBindSourceEnum value : ActivityUserBindSourceEnum.values()) {
            if (value.code.equals(code)) {
                return value.desc;
            }
        }
        return null;
    }

    public static ActivityUserBindSourceEnum getByCode(Integer code) {
        for (ActivityUserBindSourceEnum value : ActivityUserBindSourceEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }

}
