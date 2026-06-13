package com.naiterui.ehp.bs.doctor.bo;

import lombok.Data;

import java.io.Serializable;

/**
 * 商品BO
 *
 * @author guoyongxiang
 * @date 2019-05-15 14:20
 * @since 1.0.0
 */
@Data
public class SkuBO implements Serializable {

    private static final long serialVersionUID = -7962962330703903293L;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名
     */
    private String productName;

    /**
     * skuId
     */
    private Long skuId;

    private String number;

    /**
     * 药理分类ID
     */
    private Long pharmacologyClassificationId;

    /**
     * 商品全称(厂商 通用名 规格)
     */
    private String fullName;

    /**
     * 商品图地址
     */
    private String icon;

    /**
     * 是否处方药(0：否；1：是)
     */
    private Integer rx;

    /**
     * 售价(分)
     */
    private Integer salePrice;

    /**
     * 商品状态(0:下架, 1:正常)
     */
    private Integer status;

}
