package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * 工单状态
 */
public enum StatusEnum {
    TO_BE_ALLOCATED(1, "待分配"),
    PENDING(2, "待处理"),
    PROCESSING(3, "处理中"),
    COMPLETED(4, "已完成"),
    INVALID(5, "已过期"),
    TRANSFER(6, "已转交"),
    ;

    @Getter
    private String message;

    @Getter
    private Integer code;

    StatusEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    private static Map<Integer, StatusEnum> enumMap;

    static {
        enumMap = Arrays.asList(values()).stream().collect(Collectors.toMap(StatusEnum::getCode, UnaryOperator.identity()));
    }

    public static Optional<StatusEnum> getEnumByCode(Integer code){
        return Optional.ofNullable(enumMap.get(code));
    }

    public static StatusEnum getStatusEnumByCode(Integer code){
        return Optional.ofNullable(enumMap.get(code)).orElse(null);
    }

}
