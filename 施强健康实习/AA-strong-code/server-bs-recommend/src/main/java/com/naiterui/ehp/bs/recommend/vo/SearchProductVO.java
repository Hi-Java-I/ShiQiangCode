package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 搜药药品结果列表
 * @author : linhf
 * @Date : 2016年9月28日 下午6:10:14
 */
@ApiModel(value = "SearchProductVO", description = "搜药药品结果列表实体VO")
public class SearchProductVO {
    /**
     * 商品SKUID
     */
    @ApiModelProperty(value = "商品SKUID")
    private String skuId;

    /**
     * 商品salesId
     */
    @ApiModelProperty(value = "商品salesId")
    private String salesId;
    /**
     * 通用名
     */
    @ApiModelProperty(value = "通用名")
    private String commonName;

    /**
     * 是否处方0-否，1-是 rx
     */
    @ApiModelProperty(value = "是否处方0-否，1-是 rx")
    private Integer rx;
    /**
     * 是否预售0-否，1-是 rx
     */
    @ApiModelProperty(value = "是否预售0-否，1-是 rx")
    private Integer preSale;

    /**
     * 是否限购 0-否 1-是 字段或域定义：<code>limit</code>
     */
    @ApiModelProperty(value = "是否限购 0-否 1-是")
    private Integer limit;

    /**
     * 库存数量 quantity
     */
    @ApiModelProperty(value = "库存数量 quantity")
    private Integer stockQuantity;
    /**
     * 市场价 marketPrice
     */
    @ApiModelProperty(value = "市场价 marketPrice")
    private String marketPrice;
    /**
     * 购买价格 salePrice
     */
    @ApiModelProperty(value = "购买价格 salePrice")
    private String salePrice;

    /**
     * 商品图片：<code>icon</code>
     */
    @ApiModelProperty(value = "商品图片")
    private String icon;

    /**
     * 是否下架(0,否/1,是)字段或域定义：<code>soldOut</code>
     */
    @ApiModelProperty(value = "是否下架(0,否/1,是)")
    private Integer soldOut;

    /**
     * 是否支持医保支付(0,否/1,是)
     */
    @ApiModelProperty(value = "是否支持医保支付(0,否/1,是)")
    private Integer medicare;
    /**
     * 是否支持部分药店自提(0,否/1,是)
     */
    @ApiModelProperty(value = "是否支持部分药店自提(0,否/1,是)")
    private Integer takeTheir;
    /**
     * 自提文案
     */
    @ApiModelProperty(value = "自提文案")
    private String takeTheirContent;
    /**
     * 商品折扣
     */
    @ApiModelProperty(value = "商品折扣")
    private String discount;

    public String getDiscount() {
        return discount;
    }

    public void setDiscount(String discount) {
        this.discount = discount;
    }

    public String getSkuId() {
        return skuId;
    }

    public void setSkuId(String skuId) {
        this.skuId = skuId;
    }

    public String getSalesId() {
        return salesId;
    }

    public void setSalesId(String salesId) {
        this.salesId = salesId;
    }

    public String getCommonName() {
        return commonName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }

    public Integer getRx() {
        return rx;
    }

    public void setRx(Integer rx) {
        this.rx = rx;
    }

    public Integer getPreSale() {
        return preSale;
    }

    public void setPreSale(Integer preSale) {
        this.preSale = preSale;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getMarketPrice() {
        return marketPrice;
    }

    public void setMarketPrice(String marketPrice) {
        this.marketPrice = marketPrice;
    }

    public String getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(String salePrice) {
        this.salePrice = salePrice;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getSoldOut() {
        return soldOut;
    }

    public void setSoldOut(Integer soldOut) {
        this.soldOut = soldOut;
    }

    public Integer getMedicare() {
        return medicare;
    }

    public void setMedicare(Integer medicare) {
        this.medicare = medicare;
    }

    public Integer getTakeTheir() {
        return takeTheir;
    }

    public void setTakeTheir(Integer takeTheir) {
        this.takeTheir = takeTheir;
    }

    public String getTakeTheirContent() {
        return takeTheirContent;
    }

    public void setTakeTheirContent(String takeTheirContent) {
        this.takeTheirContent = takeTheirContent;
    }

}
