package com.naiterui.ehp.bs.emr.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lx
 * @date 2022/4/20 15:05
 */
public enum SurgicalOperationEnum {
    EMPTY(0, "无"),
    CRANIAL_SURGERY(1, "脑颅手术"),
    ABDOMINAL_OPERATION(2, "腹部手术"),
    THORACIC_OPERATION(3, "胸部手术"),
    BACK_SURGERY(4,"背部手术"),
    LIMB_SURGERY(5,"四肢手术"),
    FRACTURE(6,"骨折"),
    HEAD_INJURY(7,"头部外伤"),
    BURN(8,"烧伤"),
    TRAUMA(9,"外伤"),
    SCALD(10,"烫伤"),
    SPRAIN(11,"扭伤"),
    SKIN_SOFT_TISSUE_INJURY(12,"皮肤软组织损伤");

    private Integer value;
    private String desc;

    SurgicalOperationEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static SurgicalOperationEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElse(null);
    }

    public Integer getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    public static List<String> getAllSurgicalOperationDesc() {
        return Stream.of(values()).map(SurgicalOperationEnum::getDesc).collect(Collectors.toList());
    }

    public static String getAllSurgicalOperationDescString() {
        return Stream.of(values()).map(SurgicalOperationEnum::getDesc).collect(Collectors.joining(","));
    }
}
