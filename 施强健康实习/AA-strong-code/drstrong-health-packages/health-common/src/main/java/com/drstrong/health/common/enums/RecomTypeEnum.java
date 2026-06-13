package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum RecomTypeEnum {

    /**
     * 西医类型
     */
    RECOM_TYPE_WESTERN(1, "西医"),
    /**
     * 中医类型
     */
    RECOM_TYPE_CHINESE(2, "中医");

    private final Integer value;
    private final String description;

    public static Boolean isWestern(Integer code){
        return RECOM_TYPE_WESTERN.getValue().equals(code);
    }

    public static Boolean isChinese(Integer code){
        return RECOM_TYPE_CHINESE.getValue().equals(code);
    }
}
