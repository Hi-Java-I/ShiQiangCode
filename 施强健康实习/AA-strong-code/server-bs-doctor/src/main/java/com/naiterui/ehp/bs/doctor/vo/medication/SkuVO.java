/**
 *
 */
package com.naiterui.ehp.bs.doctor.vo.medication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 概述
 */
@ApiModel(value = "Sku")
public class SkuVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 5456044740663636466L;

    @ApiModelProperty(value = "skuId")
    /** sku */
    private Long skuId;

    @ApiModelProperty(value = "通用名")
    /** 通用名 */
    private String name;

    @ApiModelProperty(value = "销售价格")
    /** 销售价格 */
    private String salePrice;

    @ApiModelProperty(value = "是否默认")
    /** 是否默认 */
    private Integer isDefault;

    public SkuVO() {
        super();
    }

    public SkuVO(Long skuId, String name, String salePrice, Integer isDefault) {
        super();
        this.skuId = skuId;
        this.name = name;
        this.salePrice = salePrice;
        this.isDefault = isDefault;
    }

    public Long getSkuId() {
        return this.skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSalePrice() {
        return this.salePrice;
    }

    public void setSalePrice(String salePrice) {
        this.salePrice = salePrice;
    }

    @JsonProperty(value = "isDefault")
    public Integer getIsDefault() {
        return this.isDefault;
    }

    @JsonProperty(value = "defaultFlag")
    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
    }
}
