package com.naiterui.ehp.bs.recommend.enums;

public enum DecideEnum {
    //推荐方
    RECOMMEND(1, "推荐方"),
    //协定方
    AGREEMENT(2, "协定方"),
    //药品/药材
    MEDICATION(3, "药品/药材");

    private final Integer code;
    private final String desc;

    DecideEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }


}
