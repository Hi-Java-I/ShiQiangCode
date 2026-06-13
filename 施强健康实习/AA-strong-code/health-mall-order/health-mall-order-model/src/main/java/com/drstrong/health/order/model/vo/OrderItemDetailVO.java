package com.drstrong.health.order.model.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description OrderItemVO
 * @since 2024/1/4
 */
@Data
@Builder
public class OrderItemDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 订单类型
     */
    private Integer orderType;

    /**
     * 商品ID
     */
    private Long productId;
    /**
     * 商品名称
     */
    private String productName;
    /**
     * sku id
     */
    private Long skuId;
    /**
     * sku 名称
     */
    private String skuName;
    /**
     * 商品图
     */
    private String icon;
    /**
     * 数量
     */
    private Integer quantity;
    /**
     * 售价
     */
    private Integer salePrice;
    /**
     * 三方药店商品进货价
     */
    private Long purchasePrice;
    /**
     * 处方药标识 1：处方药；2：OTC
     */
    private Integer rx;

    private Long doctorId;

    private Long recomId;

    /**
     * 药品属性，1常用药，2特效药
     */
    private Integer medicineAttributeId;
}
