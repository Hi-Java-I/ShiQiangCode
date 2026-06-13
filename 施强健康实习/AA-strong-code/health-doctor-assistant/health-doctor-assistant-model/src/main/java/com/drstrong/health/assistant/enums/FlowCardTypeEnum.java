package com.drstrong.health.assistant.enums;


import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Objects;

@Getter
public enum FlowCardTypeEnum {

    EFFICACY_TRACKING(1,"疗效跟踪"),
    THERAPEUTIC_FEEDBACK(2,"疗效反馈"),
 ;


    private final Integer value;
    private final String description;

    FlowCardTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), code)).findFirst()
                .map(FlowCardTypeEnum::getDescription).orElse(StringUtils.EMPTY);
    }

}
