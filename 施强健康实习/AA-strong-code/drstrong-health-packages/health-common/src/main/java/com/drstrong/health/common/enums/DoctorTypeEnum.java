package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum DoctorTypeEnum {
    Doctor(2, "医生"),
    Doctor_TEAM(101, "医生团队");

    private Integer type;
    private String name;
}
