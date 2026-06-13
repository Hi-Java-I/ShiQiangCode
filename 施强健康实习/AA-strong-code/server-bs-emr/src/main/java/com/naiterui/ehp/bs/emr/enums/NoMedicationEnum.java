package com.naiterui.ehp.bs.emr.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author qiaojie
 * @date 2023/2/1
 * @description 暂无用药
 */
public enum NoMedicationEnum {

    YES(1, "暂无用药"),
    NO(0, "有用药");

    private Integer value;
    private String desc;

    NoMedicationEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static NoMedicationEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }

    public Integer getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    public static List<String> getAllAllergyDesc() {
        return Stream.of(values()).map(NoMedicationEnum::getDesc).collect(Collectors.toList());
    }

    public static String getAllAllergyDescString() {
        return Stream.of(values()).map(NoMedicationEnum::getDesc).collect(Collectors.joining(","));
    }

}
