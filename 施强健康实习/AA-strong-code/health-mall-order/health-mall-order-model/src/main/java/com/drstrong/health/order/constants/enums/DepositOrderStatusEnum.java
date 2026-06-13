package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 进销存订单状态 枚举类
 * @author: Mars
 * @date: 2021/12/25 23:55
 */
@Getter
@AllArgsConstructor
public enum DepositOrderStatusEnum implements BaseCode<Integer, String> {
    /**
     * 正式
     */
    FORMAL(1, "正式"),
    CONFIRM(2, "确认"),
    DELIVER(3, "已发货"),
    CANCEL(8, "已取消"),
    RETURNED(9, "已退款");

    private final Integer code;

    private final String name;

}
