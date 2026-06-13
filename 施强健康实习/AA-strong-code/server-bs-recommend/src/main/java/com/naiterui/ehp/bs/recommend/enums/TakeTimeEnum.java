/**
 *
 */
package com.naiterui.ehp.bs.recommend.enums;


/**
 * 中药服用时间
 */
public enum TakeTimeEnum {
    A("饭后半小时"),
    B("饭前半小时"),
    C("空腹服用"),
    D("睡前服用"),
    E("晨起服用"),
    F("其他"),
    ;
    private String value;

    TakeTimeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

}
