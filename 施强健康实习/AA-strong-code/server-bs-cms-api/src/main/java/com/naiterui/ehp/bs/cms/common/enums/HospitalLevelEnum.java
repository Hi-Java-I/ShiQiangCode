package com.naiterui.ehp.bs.cms.common.enums;

/**
 * 执业医院等级
 * @author admin
 */
public enum HospitalLevelEnum {

    NOTHING(0, "无"),
    GRADE_I_GRADE_A (1, "一级甲等"),
    GRADE_I_GRADE_B (2, "一级乙等"),
    GRADE_I_GRADE_C (3, "一级丙等"),
    GRADE_II_GRADE_A (4, "二级甲等"),
    GRADE_II_GRADE_B (5, "二级乙等"),
    GRADE_II_GRADE_C (6, "二级丙等"),
    GRADE_III_GRADE_TOP (7, "三甲特等"),
    GRADE_III_GRADE_A (8, "三级甲等"),
    GRADE_III_GRADE_B (9, "三级乙等"),
    GRADE_III_GRADE_C(10, "三级丙等");

    private int code;
    private String msg;

    HospitalLevelEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据code获取枚举
     * @param code
     * @return
     */
    public static HospitalLevelEnum getTitleEnumByCode(int code) {
        HospitalLevelEnum[] totalEnums = HospitalLevelEnum.class.getEnumConstants();
        for (HospitalLevelEnum hospitalLevelEnum : totalEnums) {
            if (hospitalLevelEnum.getCode() == code) {
                return hospitalLevelEnum;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
