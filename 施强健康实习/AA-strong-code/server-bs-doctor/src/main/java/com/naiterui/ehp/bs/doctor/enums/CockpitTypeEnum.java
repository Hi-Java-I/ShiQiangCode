package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.Arrays;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum CockpitTypeEnum {
    /**
     * 合作模式 0-医院合作 1-科室合作 2-个人合作
     */
    TYPE_HOSPITAL(0, "医院驾驶舱"),
    TYPE_DEPARTMENT(1, "科室驾驶舱"),
    TYPE_DOCTOR(2, "医生驾驶舱"),
    ;

    private Integer code;
    private String value;

    public static CockpitTypeEnum getByCode(Integer code) {
        return Arrays.stream(CockpitTypeEnum.values()).filter(cockpitTypeEnum -> Objects.equals(cockpitTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }
}
