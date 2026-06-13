package com.drstrong.health.user.enums;

import cn.hutool.core.util.ObjectUtil;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 量表记录填写状态
 * @author wuheng
 */

@Getter
public enum ScaleStatusEnum {

    /**
     * 量表记录填写状态
     */

    NO_WRITE(0, "未填写"),
    WRITE(1, "已填写");

    private Integer value;
    private String description;

    ScaleStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static ScaleStatusEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    /**
     * 对SurveySendStateEnum枚举做的转换
     *
     * @param code
     * @return
     */
    public static List<Integer> getScaleCenterStatusListForSurveySendState(Integer code) {
        if (ObjectUtil.isNull(code)) {
            return null;
        }
        switch (code) {
            case -2:
                return Arrays.asList(ScaleStatusEnum.WRITE.value);
            case -3:
                return Arrays.asList(ScaleStatusEnum.NO_WRITE.value);
            default:
                return Arrays.asList(ScaleStatusEnum.NO_WRITE.value, ScaleStatusEnum.WRITE.value);
        }
    }

}
