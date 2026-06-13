package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.naiterui.ehp.bs.cms.common.json.Fen2Yuan;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

@Data
public class OrderItemVO implements java.io.Serializable {
    private static final long serialVersionUID = -4030057555658245059L;
    /**
     * 商品ID
     */
    @ApiModelProperty(value = "商品ID")
    private Long productId;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    private String productName;
    /**
     * sku id
     */
    @ApiModelProperty(value = "sku id")
    private Long skuId;
    /**
     * 处方id
     */
    @ApiModelProperty(value = "处方id")
    private Long recomId;

    /**
     * 处方id
     */
    @ApiModelProperty(value = "处方编码")
    private String recomNumber;

    @ApiModelProperty(value = "sku 编码")
    private String skuNumber;
    /**
     * sku 名称
     */
    @ApiModelProperty(value = "sku 名称")
    private String skuName;
    /**
     * 售价
     */
    @Fen2Yuan
    @ApiModelProperty(value = "售价")
    private Integer salePrice;
    /**
     * 实付
     */
    @ApiModelProperty(value = "实付")
    private BigDecimal saleCount;
    /**
     * 数量
     */
    @ApiModelProperty(value = "数量")
    private Integer quantity;

    /**
     * 规格
     */
    @ApiModelProperty(value = "规格")
    private String specification;
}

