package com.drstrong.health.order.model.request.invoice;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class DetailItems implements Serializable {


    /**
     * 金额
     */
    @ApiModelProperty("金额")
    private BigDecimal amount;

    /**
     * 扣除金额
     */
    @ApiModelProperty("扣除金额")
    private BigDecimal deductAmount;

    /**
     * 发票行性质
     */
    @ApiModelProperty("发票行性质")
    private String invoiceLinesNature;

    /**
     * 开票名称
     */
    @ApiModelProperty("开票名称")
    private String nameForInvoice;

    /**
     * 单价
     */
    @ApiModelProperty("单价")
    private BigDecimal price;

    /**
     * 产品名称
     */
    @ApiModelProperty("产品名称")
    private String productName;

    /**
     * 数量
     */
    @ApiModelProperty("数量")
    private BigDecimal quantity;

    /**
     * 明细行序号
     */
    @ApiModelProperty("明细行序号")
    private Integer serialNumber;

    /**
     * 税额
     */
    @ApiModelProperty("税额")
    private BigDecimal taxAmount;

    /**
     * 税收分类编码
     */
    @ApiModelProperty("税收分类编码")
    private String taxClassificationCode;

    /**
     * 税收分类简称
     */
    @ApiModelProperty("税收分类简称")
    private String taxClassificationShortName;

    /**
     * 是否含税
     */
    @ApiModelProperty("是否含税")
    private Boolean taxIncluded;

    /**
     * 税率
     */
    @ApiModelProperty("税率")
    private BigDecimal taxRate;

    /**
     * 税率标志
     */
    @ApiModelProperty("税率标志")
    private String taxRateSign;

    /**
     * 计量单位
     */
    @ApiModelProperty("计量单位")
    private String unit;

    /**
     * 规格
     */
    @ApiModelProperty("规格")
    private String variant;

    /**
     * 发票明细-相关单据
     */
    @ApiModelProperty("发票明细-相关单据")
    private List<DocumentCorrelates> documentCorrelates;

    /**
     * 折扣行信息
     */
    @ApiModelProperty("折扣行信息")
    private ArDiscountItem arDiscountItem;

    /**
     * 优惠政策 Code
     */
    @ApiModelProperty("优惠政策 Code")
    private String favarablePolicyType;

}
