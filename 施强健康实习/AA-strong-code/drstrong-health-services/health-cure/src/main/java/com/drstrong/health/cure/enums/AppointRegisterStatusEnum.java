package com.drstrong.health.cure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


/**
 * @author wuheng
 * his预约查询返回状态枚举
 */

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum AppointRegisterStatusEnum {
    //0-预约成功，1-预约取消，2-过时作废，3-已取号 4-已退号
    APPOINTMENT_SUCCESSFUL(0, "预约成功"),
    APPOINTMENT_CANCEL(1, "预约取消"),
    OBSOLETE_ABANDONED(2, "过时作废"),
    TAKEN_NUMBER(3, "已取号"),
    RETURNED_NUMBER(4, "已退号"),
    ;


    private Integer value;
    private String desc;

    public static AppointRegisterStatusEnum getEnumByValue(Integer value) {
        for (AppointRegisterStatusEnum appointRegisterStatusEnum : AppointRegisterStatusEnum.values()) {
            if (value.equals(appointRegisterStatusEnum.getValue())) {
                return appointRegisterStatusEnum;
            }
        }
        return null;
    }
}
