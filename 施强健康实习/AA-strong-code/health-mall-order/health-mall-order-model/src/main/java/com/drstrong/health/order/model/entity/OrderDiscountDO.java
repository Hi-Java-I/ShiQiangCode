package com.drstrong.health.order.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description OrderDiscountDO
 * @since 2023/10/30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderDiscountDO implements Serializable {

    /**
     * @See OrderDiscountTypeEnum
     */
    private Integer type;

    /**
     * 优惠编码：套餐活动对应的活动编码--后期拓展可优惠卷编码等
     */
    private String code;

    /**
     * 优惠金额(分)
     */
    private Integer discountAmount;

}
