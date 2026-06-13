package com.naiterui.ehp.bs.doctor.enums;

/**
 * 投诉举报类型枚举
 * @author xushaohua
 * @since 2.1.1
 */
public enum ReportTypeEnum {
    PORN (1, "发布色情等不适内容"),
    CHEAT (2, "存在欺诈行为"),
    INFRINGEMENT (3, "存在侵权行为"),
    THEFT_ACCOUNT (4, "账号盗用");

    private final int value;
    private final String name;

    ReportTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    public int value() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }

    public static ReportTypeEnum typeFromValue(int value) {
        for (ReportTypeEnum type : ReportTypeEnum.values()) {
            if (value == type.value) {
                return type;
            }
        }
        return null;
    }
}
