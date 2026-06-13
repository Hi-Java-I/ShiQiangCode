/**
 *
 */
package com.naiterui.ehp.bs.recommend.enums;

/**
 * 中药配方颗粒服用方式
 */
public enum GrainTakeModeEnum {
	A("一天1次，一次1袋"),
    B("一天2次，一次1袋"),
    C("一天3次，一次1袋"),
    D("遵医嘱"),

    ;
    private String value;

    GrainTakeModeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

}
