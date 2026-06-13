package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author huangpeng
 * @description 进销存订单退货状态
 * @since 2023/12/4
 */
@Getter
@AllArgsConstructor
public enum ReturnedStatusEnum implements BaseCode<Integer, String> {

    NOT_RETURNED(0, "未退货"),
    IN_RETURN(1, "退货中"),
    RETURNED(2, "已退货");

    private Integer code;

    private String name;

}
