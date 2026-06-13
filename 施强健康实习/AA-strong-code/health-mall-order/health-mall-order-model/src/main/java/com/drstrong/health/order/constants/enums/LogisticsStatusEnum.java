package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 物流状态 枚举类
 * @author: Mars
 * @date: 2021/12/25 23:55
 */
@Getter
@AllArgsConstructor
public enum LogisticsStatusEnum implements BaseCode<Integer, String> {
    /**
     * 暂无
     */
    NONE(0, "暂无"),
    PICKUP(1, "已揽收"),
    ON_WAY(2, "运输中"),
    RECEIVED(3, "已签收"),
    REJECT(4, "拒收");

    private final Integer code;

    private final String name;

    public static String getNameByCode(Integer code) {
        for (LogisticsStatusEnum logisticsStatusEnum : LogisticsStatusEnum.values()) {
            if (logisticsStatusEnum.getCode().equals(code)) {
                return logisticsStatusEnum.getName();
            }
        }
        return null;
    }

}
