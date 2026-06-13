/**
 *
 */
package com.naiterui.ehp.bs.recommend.enums;


/**
 * 中药饮片服用方式
 */
public enum FriedTakeModeEnum {
    A("200ml包，一天2次"),
    B("150ml包，一天2次"),
    C("100ml，一天3次"),
    D("200ml，一天3次"),
    ;
    private String value;

    FriedTakeModeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

}
