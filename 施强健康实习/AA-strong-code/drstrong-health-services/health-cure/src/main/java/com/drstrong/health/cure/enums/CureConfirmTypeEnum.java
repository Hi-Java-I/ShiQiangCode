package com.drstrong.health.cure.enums;

import com.drstrong.health.common.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum CureConfirmTypeEnum {
    //0-未确认，1-同意，2-不同意，3-健管沟通后同意
    UN_CONFIRMED(0, "未确认"),
    AGREE(1, "同意"),
    NOT_AGREE(2, "不同意"),
    AGREE_AFTER_COMMUNICATION(3, "健管沟通后同意");


    private Integer value;
    private String desc;

    public static CureConfirmTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(creatorTypeEnum -> Objects.equals(creatorTypeEnum.getValue(), value)).findFirst().orElseThrow(() -> new BusinessException("没有找到对应的枚举！"));
    }

    public static PayServerPayStatusEnum getStatusById(Integer value) {
        for (PayServerPayStatusEnum payStatus : PayServerPayStatusEnum.values()) {
            return payStatus;
        }
        return null;
    }
}
