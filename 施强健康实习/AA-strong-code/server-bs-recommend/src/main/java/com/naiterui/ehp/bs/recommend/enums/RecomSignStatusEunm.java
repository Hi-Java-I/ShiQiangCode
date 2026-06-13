package com.naiterui.ehp.bs.recommend.enums;

/**
 * 处方签署状态
 */
public enum RecomSignStatusEunm {

    WAITING_SIGNED(0, "等待签约"),
    SIGNEDING(1, "签约中"),
    ALREADY_SIGNED(2, "已签约"),
    PAST_DUE(3, "过期"),
    TURN_DOWN_SIGNED(4, "拒签"),
    STATUS_EXCEPTION(-2, "拒签");

    private int code;
    private String info;

    RecomSignStatusEunm(int code, String info) {
        this.code = code;
        this.info = info;
    }

    public int getCode() {
        return this.code;
    }

    public String getInfo() {
        return this.info;
    }
}
