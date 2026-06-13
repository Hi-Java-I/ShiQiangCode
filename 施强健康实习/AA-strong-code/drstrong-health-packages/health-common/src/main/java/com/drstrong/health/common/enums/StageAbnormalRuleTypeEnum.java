package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum StageAbnormalRuleTypeEnum {

    VISIT_UNQUALIFIED(1, "拜访不达标"),
    BD_VISIT_UNQUALIFIED(2, "BD拜访不达标"),
    MANAGER_VISIT_UNQUALIFIED(3, "经理拜访不达标"),
    ASSIST_VISIT_UNQUALIFIED(4, "协访不达标"),
    STAGNATION(5, "停滞"),
    SILENCE(6, "沉默"),
    CUSTOMIZE(99, "自定义"),
    ;

    private final Integer value;
    private final String description;

    StageAbnormalRuleTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static StageAbnormalRuleTypeEnum getByValue(Integer value) {
        return Arrays.stream(values())
                .filter(item -> item.getValue().equals(value))
                .findFirst()
                .orElse(null);
    }
}
