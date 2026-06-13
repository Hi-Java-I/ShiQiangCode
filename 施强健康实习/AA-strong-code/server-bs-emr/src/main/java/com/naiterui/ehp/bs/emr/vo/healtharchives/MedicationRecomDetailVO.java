package com.naiterui.ehp.bs.emr.vo.healtharchives;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zws
 * 西药药品
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicationRecomDetailVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 3075002457019795937L;
    private Long id;
    private Long recommendId;
    @ApiModelProperty("商品ID")
    private Long pid;
    @ApiModelProperty("skuId")
    private Long skuId;
    @ApiModelProperty("药品名称")
    private String name;
    @ApiModelProperty("通用名")
    private String commonName;
    @ApiModelProperty("购买数量")
    private Integer quantity;
    private Date createdAt;
    private Date changedAt;
    /**
     * 用法用量
     */
    @ApiModelProperty("用法用量")
    private String usages;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String bakup;

    /**
     * 用量周期
     */
    @ApiModelProperty("用量周期")
    private Double dosageCycle;

    /**
     * 用量周期单位
     */
    @ApiModelProperty("用量周期单位")
    private String dosageCycleUnit;

    /**
     * 用量次数
     */
    @ApiModelProperty("用量次数")
    private String dosageCount;

    /**
     * 每次用量
     */
    @ApiModelProperty("每次用量")
    private String eachDosageCount;

    /**
     * 每次用量单位
     */
    @ApiModelProperty("每次用量单位")
    private String eachDoseUnit;

    /**
     * 用药周期
     */
    @ApiModelProperty("用药周期")
    private Double drugCycle;

    /**
     * 用药周期单位
     */
    @ApiModelProperty("用药周期单位")
    private String drugCycleUnit;

    /**
     * 推荐数量单位
     */
    @ApiModelProperty("推荐数量单位")
    private String quantityUnit;

    /**
     * 服用方法
     */
    @ApiModelProperty("服用方法")
    private String usageMethod;

    /**
     * 服用时间
     */
    @ApiModelProperty("服用时间")
    private String usageTime;

    /**
     * 商品价格
     */
    private Integer salePrice;

    @ApiModelProperty("商品价格 （元）")
    private BigDecimal salePriceF2Y;

    @ApiModelProperty("商品图片")
    private String imageUrl;
}