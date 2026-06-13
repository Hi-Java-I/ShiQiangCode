package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zzw
 * @Create 2025/11/11
 */
@AllArgsConstructor
@Getter
public enum CureConsultTypeEnum {

    GRAPHIC_CONSULTATION(0, "图文咨询"),
    VIDEO_CONSULTATION(1, "视频咨询"),
    PHONE_CONSULTATION(2, "电话咨询");

    private final Integer value;

    private final String description;
}
