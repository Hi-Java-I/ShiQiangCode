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
public enum AccessTypeEnum {

    ACCESS_TYPE_IM(1, "IM触达"),
    ACCESS_TYPE_SMS(2, "SMS触达"),
    ACCESS_TYPE_PHONE(3, "虚拟电话触达"),
    ACCESS_TYPE_WORKORDER(4, "工单触达");

    private final Integer code;
    private final String description;

    public static AccessTypeEnum getEnumByCode(String code) {
        return Arrays.stream(AccessTypeEnum.values())
                .filter(accessTypeEnum -> Objects.equals(accessTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }
}
