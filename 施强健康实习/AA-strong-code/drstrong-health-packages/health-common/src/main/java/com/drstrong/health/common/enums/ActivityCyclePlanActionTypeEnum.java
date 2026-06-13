package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zws
 */
@Getter
public enum ActivityCyclePlanActionTypeEnum {

    /**
     * 量表
     */
    SURVEY(1, "量表收集"),

    /**
     * 检查单
     */
    CHECKLIST(2, "检查单收集");

    private final Integer code;
    private final String des;

    ActivityCyclePlanActionTypeEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static ActivityCyclePlanActionTypeEnum getByCode(Integer code) {
        return Arrays.stream(ActivityCyclePlanActionTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode()))
                .findFirst().orElse(null);
    }
}
