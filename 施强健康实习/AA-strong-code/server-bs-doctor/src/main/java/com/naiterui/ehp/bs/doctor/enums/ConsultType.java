package com.naiterui.ehp.bs.doctor.enums;

/**
 * 咨询类型枚举
 * @author Amber
 * @since 1.0.0
 */
public enum ConsultType {
    MESSAGE (1, "messageConsult"),
    PHONE (2, "phoneConsult"),
    VIDWO (4, "videoConsult");
    private final int value;
    private final String name;

    ConsultType(int value, String name) {
        this.value = value;
        this.name = name;
    }

    /**
     * 获取枚举code值
     * ConsultType.code()
     * @Author Amber
     * @Date 2016年1月13日
     * @since 1.0.0
     * @return
     */
    public int value() {
        return this.value;
    }

    /**
     * 获取标签名
     * ConsultType.getName()
     * @Author Amber
     * @Date 2016年1月13日
     * @since 1.0.0
     * @return
     */
    public String getName() {
        return this.name;
    }

    // public static List<E>
    /**
     * <根据标签值获取标签枚举对象>
     * ConsultType.typeFromValue()
     * @Author Amber
     * @Date 2016年1月13日
     * @since 1.0.0
     * @param value
     * @return
     */
    public static ConsultType typeFromValue(int value) {
        for (ConsultType type : ConsultType.values()) {
            if (value == type.value) {
                return type;
            }
        }
        return null;
    }
}
