package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName: CanNotOrderReasonEnum
 * @Author:fant
 * @Description: 订单不可下单原因枚举
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum CanNotOrderReasonEnum implements BaseCode<Integer,String> {
    /**
     * 商品下架无法购买
     */
    OFF_REASON(0,"该商品下架，暂无法购买，请联系医生重新开具"),

    /**
     * 库存不足无法购买
     */
    WARE_DEFICIENCY(1,"该商品库存不足")
    ;
    private Integer code;

    private String name;

}
