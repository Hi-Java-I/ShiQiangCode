package com.drstrong.health.assistant.enums;

import com.drstrong.health.common.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * @ClassName CreatorTypeEnum
 * @Description
 * @Author xuchenkang
 * @Date 2024/12/16 10:54
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum CreatorTypeEnum {
    PATIENT(0,"患者"),
    DOCTOR(1,"医生"),
    ASSISTANT(2,"医助");


    private Integer value;
    private String desc;

    public static CreatorTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(creatorTypeEnum -> Objects.equals(creatorTypeEnum.getValue(), value)).findFirst().orElseThrow(() -> new BusinessException("没有找到对应的枚举！"));
    }
    public static CreatorTypeEnum getStatusById(Integer value) {
        for (CreatorTypeEnum payStatus : CreatorTypeEnum.values()) {
            return payStatus;
        }
        return null;
    }
}
