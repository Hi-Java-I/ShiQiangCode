package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class CouponVO {

    /**
     * ID
     */
    private Long id;
    /**
     * 优惠券名称
     */
    private String name;
    /**
     * 显示给用户的使用规则
     */
    private String useInfo;
    /**
     * 代金券使用范围。0表示全场，1表示按商品
     */
    private Integer rangeType;
    /**
     * 使用范围列表
     */
    private String ranges;
    /**
     * 分为单位
     */
    private Integer money;
}
