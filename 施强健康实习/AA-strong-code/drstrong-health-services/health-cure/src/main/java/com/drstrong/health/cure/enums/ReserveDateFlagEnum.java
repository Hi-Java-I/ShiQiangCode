package com.drstrong.health.cure.enums;

/**
 * 预约单是否一致
 */
public enum ReserveDateFlagEnum {

    NO(1,"已挂号无医院挂号日期"),
    YES(2,"已挂号已确认医院挂号日期"),
    ;

    private Integer value;
    private String desc;

    public Integer getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    ReserveDateFlagEnum() {
    }

    ReserveDateFlagEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static ReserveDateFlagEnum getReserveStateEnum(Integer value) {
        for (ReserveDateFlagEnum reserveState : ReserveDateFlagEnum.values()) {
            if (value.equals(reserveState.getValue())) {
                return reserveState;
            }
        }
        return null;
    }

}
