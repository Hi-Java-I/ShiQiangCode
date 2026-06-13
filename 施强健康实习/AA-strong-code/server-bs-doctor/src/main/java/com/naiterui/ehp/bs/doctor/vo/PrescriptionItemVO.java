package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 处方单用药详情VO
 * <P>File name : RecommandDrugItemVO.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年8月12日 </P>
 */
public class PrescriptionItemVO {
    /**
     * 商编：<code>productId</code>
     */
    private Long productId;
    /**
     * 规格id：<code>skuId</code>
     */
    private Long skuId;
    /**
     * 用法用量：<code>usage</code>
     */
    @JsonInclude(Include.NON_NULL)
    private String usage;
    /**
     * 备注：<code>bakup</code>
     */
    @JsonInclude(Include.NON_NULL)
    private String bakup;

    /**
     * 推荐数量：<code>quantity</code>
     */
    private Integer quantity;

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

    /**
     * @return Integer 取得域 quantity 的方法。
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * @param quantity 对域 quantity 的设置方法.
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

}
