package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;


/**
 * 推荐用药明细
 * @author guoyongxiang
 * @since 2.9.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecomSafeItemParamVO implements Serializable {


    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1813801038242464339L;


    /**
     * 商品sku编号
     */
    @ApiModelProperty(value = "skuId", required = true)
    private Long skuId;

    /**
     * 推荐数量
     */
    @ApiModelProperty(value = "推荐用药数量——【医生端V3.4.0-by gongbaoqiang】")
    private Integer quantity;  
    
    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名", required = true)
    private String productName;

    /**
     * 通用名
     */
    @ApiModelProperty(value = "通用名", required = true)
    private String commonName;
    
    
    /**
     * 通用名+规格
     */
    @ApiModelProperty(value = "通用名+规格", required = true)
    private String recomName;

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
  

    public String getProductName() {
        return productName;
    }

    public String getCommonName() {
        return commonName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }
    
    

    public String getRecomName() {
        return recomName;
    }

    public void setRecomName(String recomName) {
        this.recomName = recomName;
    }

    @Override
    public String toString() {
        return String.format("RecomSafeItemParamVO [skuId=%s, quantity=%s, productName=%s, commonName=%s, recomName=%s]", skuId, quantity, productName, commonName, recomName);
    }

    

    

   

   
}
