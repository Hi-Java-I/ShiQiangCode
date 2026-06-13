package com.naiterui.ehp.bs.recommend.vo;

import lombok.Data;

/**
 * @Auther: zkp
 * @Date: 2021/7/22
 */
@Data
public class AddCartDetailVO {
    private Long skuId;
    /**
     * 商品数量
     */
    private Integer quantity;

    private String skuCode;

    /**
     * 店铺id，自营为0
     */
    private Long storeId;

    private Integer productType;
}
