package com.drstrong.health.common.enums;


/**
 * @author liuyi
 */

public enum BdAccompanyPatientStatusEnum {
    /**
     * 待补充信息
     */
    PENDING_COMPLETION(0, "待完善信息"),
    /**
     * 已完善待绑定
     */
    COMPLETED_PENDING_BINDING(1, "待扫码绑定医生"),
    /**
     * 已绑定待确认复诊
     */
    BOUND_PENDING_CONFIRMATION(2, "待确认复诊时间"),
    /**
     * 待确认预病历
     */
    CONFIRMED_REVISIT(3, "已确认复诊日期"),
    /**
     * 待确认预病历
     */
    CONFIRMED_PRE_MEDICAL_RECORD(4, "待确认预病历"),
    /**
     * 待支付处方
     */
    PENDING_PAYMENT_PRESCRIPTION(5, "待支付处方")

    ;

    private final Integer code;
    private final String desc;

    BdAccompanyPatientStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }
    public String getDesc() {
        return desc;
    }
    public static BdAccompanyPatientStatusEnum getByCode(Integer code) {
        for (BdAccompanyPatientStatusEnum bdAccompanyPatientStatusEnum : BdAccompanyPatientStatusEnum.values()) {
            if (bdAccompanyPatientStatusEnum.getCode().equals(code)) {
                return bdAccompanyPatientStatusEnum;
            }
        }
        return null;
    }
}
