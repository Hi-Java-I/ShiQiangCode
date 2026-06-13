package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum AggSearchSourceEnum {

    HOME_MEDICINE_SEARCH(0, "首页空中药品搜索入口"),
    ADD_MEDICINE_SEARCH(1, "添加药品搜索入口");

    private Integer code;
    private String description;
}
