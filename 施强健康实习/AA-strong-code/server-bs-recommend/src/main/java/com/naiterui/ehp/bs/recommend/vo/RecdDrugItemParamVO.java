package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;

/**
 * 推荐用药明细
 * <P>File name : RecdDrugItemParamVO.java </P>
 * <P>Author : zhouyanxin </P>
 * <P>Date : 2015年6月27日 </P>
 */
public class RecdDrugItemParamVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 2156152336277685149L;

    /**
     * 商品编号
     */
    private Long productId;

    /**
     * 商品sku编号
     */
    private Long skuId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 通用名
     */
    private String commonName;

    /**
     * 推荐购买数量
     */
    private int quantity;

    /**
     * 用法用量
     */
    private String usage;

    /**
     * 备注
     */
    private String bakup;

    /**
     * @return Long 取得域 productId 的方法。
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * @param productId 对域 productId 的设置方法.
     */
    public void setProductId(Long productId) {
        this.productId = productId;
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
     * @return String 取得域 productName 的方法。
     */
    public String getProductName() {
        return productName;
    }

    /**
     * @param productName 对域 productName 的设置方法.
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCommonName() {
        return commonName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }

    /**
     * @return int 取得域 quantity 的方法。
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * @param quantity 对域 quantity 的设置方法.
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * @return String 取得域 usage 的方法。
     */
    public String getUsage() {
        return usage;
    }

    /**
     * @param usage 对域 usage 的设置方法.
     */
    public void setUsage(String usage) {
        this.usage = usage;
    }

    /**
     * @return String 取得域 bakup 的方法。
     */
    public String getBakup() {
        return bakup;
    }

    /**
     * @param bakup 对域 bakup 的设置方法.
     */
    public void setBakup(String bakup) {
        this.bakup = bakup;
    }

}
