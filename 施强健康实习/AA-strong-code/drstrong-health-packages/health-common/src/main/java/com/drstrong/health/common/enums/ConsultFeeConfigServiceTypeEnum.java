package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author zzw
 * @Create 2025/11/11
 */
@AllArgsConstructor
@Getter
@Slf4j
public enum ConsultFeeConfigServiceTypeEnum {

    GRAPHIC_CONSULTATION(0, "图文咨询"),
    VIDEO_CONSULTATION(1, "视频咨询"),
    PHONE_CONSULTATION(2, "电话咨询");

    private final Integer value;

    private final String description;

    /**
     * 根据服务类型枚举value值获取服务类型名称
     *
     * @param typeEnumValue
     * @return {@link String }
     */
    public static String getServiceTypeName(Integer typeEnumValue) {
        for (ConsultFeeConfigServiceTypeEnum type : ConsultFeeConfigServiceTypeEnum.values()) {
            if (type.getValue().equals(typeEnumValue)) {
                return type.getDescription();
            }
        }
        log.error("未找到对应的服务类型枚举值:{}", typeEnumValue);
        return "咨询";
    }
}
