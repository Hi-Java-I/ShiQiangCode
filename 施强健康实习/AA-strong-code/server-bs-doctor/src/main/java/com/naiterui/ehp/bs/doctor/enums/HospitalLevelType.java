/**
 * 
 */
package com.naiterui.ehp.bs.doctor.enums;

/**
 * @author Liudelong
 *         医院等级枚举类
 * @since 2.0.0
 */
public enum HospitalLevelType {

    THREE_TOP (7),// 三级特等
    THREE_GRADE_A (8),// 三级甲等
    THREE_GRADE_B (9),// 三级乙等
    THREE_GRADE_C (10),// 三级丙等
    TWO_GRADE_A (4),// 二级甲等
    TWO_GRADE_B (5),// 二级乙等
    TWO_GRADE_C (6),// 二级丙等
    ONE_GRADE_A (1),// 一级甲等
    ONE_GRADE_B (2),// 一级乙等
    ONE_GRADE_C (3),// 一级丙等
    GRADE_DEFALT (0);// 无等级

    private Integer levelType;

    /**
     * 构造函数
     */
    HospitalLevelType(Integer levelType) {
        this.levelType = levelType;
    }

    public Integer getLevelType() {
        return levelType;
    }

}
