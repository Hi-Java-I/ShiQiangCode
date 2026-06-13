package com.naiterui.ehp.bs.recommend.bean;

import lombok.Data;

import java.io.Serializable;

@Data
public class RecommandDrugItem implements Serializable {
    private static final long serialVersionUID = 296088700826118755L;

    /**
     * 商编 药品编号
     */
    private Long productId;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 购买数量
     */
    private Integer quantity;

    /**
     * 用法用量
     */
    private String usage;

    /**
     * 备注
     */
    private String bakup;
}
