package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@AllArgsConstructor
@Getter
public enum StageAbnormalStatusEnum {

    IN_PROGRESS(0, "进行中"),

    ENDED(1, "已结束");

    private final Integer value;

    private final String description;
}
