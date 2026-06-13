package com.drstrong.health.common.enums;

import lombok.Getter;

@Getter
public enum CustomerRelationBusinessTypeEnum {

    VISIT(1, "拜访"),
    ;

    private final Integer value;
    private final String description;

    CustomerRelationBusinessTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }
}
