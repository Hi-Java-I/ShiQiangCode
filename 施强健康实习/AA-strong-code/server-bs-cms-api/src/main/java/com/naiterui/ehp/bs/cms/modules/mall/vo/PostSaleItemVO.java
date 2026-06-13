package com.naiterui.ehp.bs.cms.modules.mall.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * <pre>
 *   售后订单商品明细
 * </pre>
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)

public class PostSaleItemVO implements java.io.Serializable {
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;
    /**
     * 订单ID
     */
    @ApiModelProperty(value = "订单ID")
    private Long salesId;
    /**
     * 处方ID
     */
    @ApiModelProperty(value = "处方ID")
    private Long recomId;

    /**
     * 安全分类，1：处方药；2：otc
     */
    @ApiModelProperty(value = "处方类型")
    private Integer nmpaType;

    /**
     * sku id
     */
    @ApiModelProperty(value = "sku id")
    private Long skuId;

    /**
     * 文件路径
     */
    @ApiModelProperty(value = "sku image")
    private String path;
    
    /**
     * sku id
     */
    @ApiModelProperty(value = "skuNumber")
    private String skuNumber;
    /**
     * sku 名称
     */
    @ApiModelProperty(value = "sku 名称")
    private String skuName;
    /**
     * 数量
     */
    @ApiModelProperty(value = "数量")
    private BigDecimal quantity;
    /**
     * 售价
     */
    @ApiModelProperty(value = "售价")
    private String salePrice;
    /**
     * 售价
     */
    @ApiModelProperty(value = "实付")
    private String realPay;

    @ApiModelProperty(value = "中宝反馈合格数量")
    private BigDecimal countOk;
    @ApiModelProperty(value = "中宝反馈总数量")
    private BigDecimal erpcount;
    @ApiModelProperty(value = "中宝反馈总数量")
    private BigDecimal countFail;
    /**
     * 退货数量
     */
    @ApiModelProperty(value = "退货数量")
    private BigDecimal returnQuantity;
    /**
     * 退款金额
     */
    @ApiModelProperty(value = "实退金额")
    private String returnPrice;

    @ApiModelProperty("应退金额(元)")
    private BigDecimal shouldRefund;
    /**
     * 规格
     */
    @ApiModelProperty(value = "规格")
    private String specification;
}
