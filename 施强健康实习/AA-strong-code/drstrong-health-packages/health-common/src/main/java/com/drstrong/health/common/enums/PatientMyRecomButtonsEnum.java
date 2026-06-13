package com.drstrong.health.common.enums;

/**
 * 患者端-我的处方-按钮枚举
 */
public enum PatientMyRecomButtonsEnum {

    /**
     * 立即购买、申请续方、续方申请记录、去订单中支付
     */
    APPLY_AGAIN(1, "申请续方"),
    BUY_NOW(2, "立即购买"),
    RENEWAL_APPLY_RECORD(3, "续方申请记录"),
    GO_TO_PAY(4, "立即支付");

    private final Integer code;
    private final String value;

    PatientMyRecomButtonsEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }

    public static String getValueByCode(Integer code) {
        for (PatientMyRecomButtonsEnum value : PatientMyRecomButtonsEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getValue();
            }
        }
        return null;
    }


}
