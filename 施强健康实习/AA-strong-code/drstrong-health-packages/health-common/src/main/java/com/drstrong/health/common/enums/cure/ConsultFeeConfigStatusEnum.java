package com.drstrong.health.common.enums.cure;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *
 *
 * @author liuqiuyi
 * @date 2025/10/30 14:35
 */
@Getter
@AllArgsConstructor
public enum ConsultFeeConfigStatusEnum {

    /**
     * 未启用
     */
    DISABLED(0, "未启用"),

    /**
     * 启用
     */
    ENABLED(1, "启用");

    private final Integer code;
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static ConsultFeeConfigStatusEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ConsultFeeConfigStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否启用
     */
    public boolean isEnabled() {
        return this == ENABLED;
    }

    /**
     * 判断是否禁用
     */
    public boolean isDisabled() {
        return this == DISABLED;
    }
}
