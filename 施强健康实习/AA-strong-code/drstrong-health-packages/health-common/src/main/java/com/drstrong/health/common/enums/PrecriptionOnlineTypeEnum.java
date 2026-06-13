package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum PrecriptionOnlineTypeEnum {

    /**
     * 线上
     */
    ONLINE(1, "线上"),
    /**
     * 线下
     */
    OFFLINE(2, "线下");

    private final Integer value;
    private final String description;

    public static Boolean isOnline(Integer code){
        return ONLINE.getValue().equals(code);
    }

    public static Boolean isOffine(Integer code){
        return OFFLINE.getValue().equals(code);
    }
}
