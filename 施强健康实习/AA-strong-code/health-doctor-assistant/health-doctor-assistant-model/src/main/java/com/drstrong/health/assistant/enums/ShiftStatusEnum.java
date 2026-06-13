package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum ShiftStatusEnum {
    ON_DUTY(0, "坐班中(接收)"),
    REST(1, "休息"),
    ON_DUTY_REJECT(2, "坐班中(拒收)")
    ;

    private final Integer value;
    private final String description;

    ShiftStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(ShiftStatusEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(ShiftStatusEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static boolean isOnDuty(Integer value) {
        return ON_DUTY.value.equals(value);
    }

    public static boolean isRest(Integer value) {
        return REST.value.equals(value);
    }

}
