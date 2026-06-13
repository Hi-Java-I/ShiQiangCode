package com.naiterui.ehp.bs.recommend.vo.dto;

import java.io.Serializable;

public class IMRecomSendItemDTO implements Serializable {

    /**
     * 序列化：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6258587365673445132L;

    private Long productId;
    private Long skuId;
    private String productName;
    private int quantity;
    private String usage;
    private String bakup;

    public IMRecomSendItemDTO() {
        super();
    }

    public IMRecomSendItemDTO(Long productId, Long skuId, String productName, int quantity, String usage, String bakup) {
        super();
        this.productId = productId;
        this.skuId = skuId;
        this.productName = productName;
        this.quantity = quantity;
        this.usage = usage;
        this.bakup = bakup;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUsage() {
        return usage;
    }

    public void setUsage(String usage) {
        this.usage = usage;
    }

    public String getBakup() {
        return bakup;
    }

    public void setBakup(String bakup) {
        this.bakup = bakup;
    }

}
