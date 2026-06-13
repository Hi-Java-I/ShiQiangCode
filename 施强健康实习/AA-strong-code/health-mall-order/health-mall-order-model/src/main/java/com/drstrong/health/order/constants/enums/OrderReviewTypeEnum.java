package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName: OrderReviewEnum
 * @Author:fant
 * @Description: 订单点评类型枚举类
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum OrderReviewTypeEnum implements BaseCode<Integer,String> {

    /**
     * 订单点评类型
     */
    REVIEW_TYPE_ADD(1,"新增订单点评:"),
    REVIEW_TYPE_EDIT(2,"编辑订单点评:"),
    REVIEW_TYPE_REMOVE(3,"删除订单点评"),
    ;


    private Integer code;

    private String name;

    public static String getReviewTypeName(Integer value) {
        for (OrderReviewTypeEnum orderReviewTypeEnum : OrderReviewTypeEnum.values()) {
            if (value.equals(orderReviewTypeEnum.getCode())) {
                return orderReviewTypeEnum.getName();
            }
        }
        return "";
    }
}
