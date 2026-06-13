package com.drstrong.health.cure.enums;

import com.drstrong.health.common.exception.BusinessException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 预约挂号统计查询类型
 */
@Getter
public enum StatisticsTypeEnum {

    HOSPITAL(1,"医院"),
    DEPARTMENT(2,"部门"),
    DOCTOR(3,"医生"),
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

    StatisticsTypeEnum() {
    }

    StatisticsTypeEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static StatisticsTypeEnum getByValue(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), code)).findFirst().orElseThrow(() -> new BusinessException("未找到查询类型！"));
    }


    public static StatisticsTypeEnum getReserveStateEnum(Integer value) {
        for (StatisticsTypeEnum reserveState : StatisticsTypeEnum.values()) {
            if (value.equals(reserveState.getValue())) {
                return reserveState;
            }
        }
        return null;
    }

}
