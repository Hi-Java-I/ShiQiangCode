package com.naiterui.ehp.bs.doctor.enums;

import lombok.Getter;

@Getter
public enum RemoveTeamEnum {

    REMOVE (1, "移除团队"),
    REMOVED (2, "主动退群");

    private final int value;
    private final String name;

    RemoveTeamEnum(int value, String name) {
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
    public static RemoveTeamEnum typeFromValue(int value) {
        for (RemoveTeamEnum type : RemoveTeamEnum.values()) {
            if (value == type.value) {
                return type;
            }
        }
        return null;
    }
}
