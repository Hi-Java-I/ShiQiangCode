package com.drstrong.health.assistant.enums;


import com.drstrong.health.common.enums.WorkOrderBusinessTypeEnum;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum EvaluateResultEnum {

    NOT_EVALUATED(0,""),
    VERY_DISSATISFIED(1,"很不满意"),
    DISSATISFIED(2,"不满意"),
    COMMONLY(3,"一般"),
    SATISFIED(4,"满意"),
    VERY_SATISFIED(5,"很满意");


    private final Integer value;
    private final String description;

    EvaluateResultEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), code)).findFirst()
                .map(EvaluateResultEnum::getDescription).orElse(StringUtils.EMPTY);
    }

}
