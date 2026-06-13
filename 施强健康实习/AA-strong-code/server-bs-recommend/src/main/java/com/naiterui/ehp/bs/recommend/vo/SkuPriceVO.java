/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;

/**
 * 商品价格VO

 * @since 2.9.2
 */
public class SkuPriceVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -2779870412142986634L;
    /*
     * 商品ID
     */
    private Long pid;
    /*
     * skuId
     */
    private Long skuId;
    /*
     * 销售价(单位分)
     */
    private Integer salePrice;
    /*
     * 购买价(单位分)
     */
    private Integer marketPrice;

    /**
     * 构造函数
     */
    public SkuPriceVO() {
        super();
    }

    /**
     * 构造函数
     * @param pid
     * @param skuId
     * @param salePrice
     * @param marketPrice
     */
    public SkuPriceVO(Long pid, Long skuId, Integer salePrice, Integer marketPrice) {
        super();
        this.pid = pid;
        this.skuId = skuId;
        this.salePrice = salePrice;
        this.marketPrice = marketPrice;
    }

    /**
     * @return Long 取得域 pid 的方法。
     */
    public Long getPid() {
        return pid;
    }

    /**
     * @param pid 对域 pid 的设置方法.
     */
    public void setPid(Long pid) {
        this.pid = pid;
    }

    /**
     * @return Long 取得域 skuId 的方法。
     */
    public Long getSkuId() {
        return skuId;
    }

    /**
     * @param skuId 对域 skuId 的设置方法.
     */
    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    /**
     * @return Integer 取得域 salePrice 的方法。
     */
    public Integer getSalePrice() {
        return salePrice;
    }

    /**
     * @param salePrice 对域 salePrice 的设置方法.
     */
    public void setSalePrice(Integer salePrice) {
        this.salePrice = salePrice;
    }

    /**
     * @return Integer 取得域 marketPrice 的方法。
     */
    public Integer getMarketPrice() {
        return marketPrice;
    }

    /**
     * @param marketPrice 对域 marketPrice 的设置方法.
     */
    public void setMarketPrice(Integer marketPrice) {
        this.marketPrice = marketPrice;
    }

}
