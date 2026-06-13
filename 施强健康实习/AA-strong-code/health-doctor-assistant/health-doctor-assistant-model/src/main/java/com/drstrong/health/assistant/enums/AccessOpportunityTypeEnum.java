package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author huangpeng
 * @description AccessTypeEnum
 * @since 2024/11/21
 */
@Getter
@AllArgsConstructor
public enum AccessOpportunityTypeEnum {

    DELAY_TIME(1, "延迟时间(秒)"),
    CRON_EXPRESSION(2, "cron表达式");

    private final Integer code;
    private final String description;

    public static AccessOpportunityTypeEnum getEnumByCode(String code) {
        return Arrays.stream(AccessOpportunityTypeEnum.values())
                .filter(accessOpportunityTypeEnum -> Objects.equals(accessOpportunityTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }
}
