package com.drstrong.health.user.enums;

public enum TaxAndBankStatusEnum {
    /**
     * 已完成：已完成临税登记但无银行卡
     *
     * （2）未完成：除已完成临税登记的其他状态且无银行卡
     *
     * （3）已完成已提交：已完成临税登记且提交了银行卡
     */
    UNFINISHED(0, "未完成"),
    FINISHED(1, "已完成"),
    FINISHED_SUBMITTED(2, "已完成已提交");

    private final Integer value;
    private final String desc;

    TaxAndBankStatusEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public Integer getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    //通过value获取desc
    public static String getDescByValue(Integer value) {
        for (TaxAndBankStatusEnum statusEnum : TaxAndBankStatusEnum.values()) {
            if (statusEnum.getValue().equals(value)) {
                return statusEnum.getDesc();
            }
        }
        return null;
    }
}
