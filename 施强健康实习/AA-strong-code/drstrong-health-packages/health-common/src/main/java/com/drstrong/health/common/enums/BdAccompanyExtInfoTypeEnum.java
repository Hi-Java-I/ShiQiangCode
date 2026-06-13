package com.drstrong.health.common.enums;


public enum BdAccompanyExtInfoTypeEnum {
    ADDRESS(1, "地址信息"),
    SYNERGY_REMARK(2, "协同备注信息"),
    TREATMENT_RECORD(3, "诊疗记录信息")
    ;

    private final Integer type;
    private final String desc;

    BdAccompanyExtInfoTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public Integer getType() {
        return type;
    }

    public String getDesc() {
        return desc;
    }
}
