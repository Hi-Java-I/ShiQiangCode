package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MedicalConditionDescriptionBussinessTypeEnum {

    GRAPHIC_CONSULTATION(0, "图文咨询"),
    PHONE_CONSULTATION(2, "电话咨询");

    private final Integer value;

    private final String description;
}
