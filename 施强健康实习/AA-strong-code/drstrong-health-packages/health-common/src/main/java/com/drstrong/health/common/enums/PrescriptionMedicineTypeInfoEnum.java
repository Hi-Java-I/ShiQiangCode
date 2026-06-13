package com.drstrong.health.common.enums;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public enum PrescriptionMedicineTypeInfoEnum {
    PLATFORM(1, "协定方"),
    DOCTOR(2, "西/中成药"),;

    private final Integer value;
    private final String description;

    PrescriptionMedicineTypeInfoEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static PrescriptionMedicineTypeInfoEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到处方来源类型对应的枚举！"));
    }

    public static String getNameByCode(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(PrescriptionMedicineTypeInfoEnum::getDescription).orElse("未知");
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
}
