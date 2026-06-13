package com.naiterui.ehp.bs.recommend.vo;

import lombok.Data;

import java.util.Date;


@Data
public class OrderItem implements java.io.Serializable {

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
    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

}
