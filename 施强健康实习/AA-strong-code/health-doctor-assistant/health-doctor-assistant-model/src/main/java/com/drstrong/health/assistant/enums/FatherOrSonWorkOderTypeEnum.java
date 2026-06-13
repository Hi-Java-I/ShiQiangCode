package com.drstrong.health.assistant.enums;

import lombok.Getter;

/**
 * @Author qjf
 * @Date 2025/01/02/17:23
 */
@Getter
public enum FatherOrSonWorkOderTypeEnum {
    FATHER_BUSINESS_TYPE(0, "工单"),
    SON_BUSINESS_TYPE(1, "子工单"),
    ;
    /**
     * 操作类型
     */
    private Integer code;

    /**
     * 描述
     */
    private String desc;

    FatherOrSonWorkOderTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
