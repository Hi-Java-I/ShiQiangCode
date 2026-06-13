package com.drstrong.health.cure.enums;

import com.drstrong.health.common.exception.BusinessException;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/12/14 10:05
 */
@Getter
public enum AppointmentStatisticsTypeEnum {
    HOSPITAL(1, "医院"),
    DEPARTMENT(2, "科室"),
    DOCTOR(3, "医生"),
    ;
    private final Integer code;
    private final String des;

    AppointmentStatisticsTypeEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static AppointmentStatisticsTypeEnum getByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElseThrow(() -> new BusinessException("未找到查询类型！"));
    }

}
