/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.require;

import java.io.Serializable;

/**
 * 求药详情
 * @author guoyongxiang
 * @since 2.3.0
 */
public class RequireDetailVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4852804367456864230L;
    /*
     * 商品ID
     */
    private Long pid;
    /*
     * 商品skuId
     */
    private Long skuId;
    /*
     * 药品名
     */
    private String name;
    /*
     * 通用名
     */
    private String commonName;
    /*
     * 数量
     */
    private Integer quantity;
    /*
     * 图标
     */
    private String image;
    /*
     * 是否处方药
     */
    private boolean isPrescribed;
    /*
     * 销售价
     */
    private String salePrice;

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
     * @return String 取得域 name 的方法。
     */
    public String getName() {
        return name;
    }

    /**
     * @param name 对域 name 的设置方法.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return String 取得域 commonName 的方法。
     */
    public String getCommonName() {
        return commonName;
    }

    /**
     * @param commonName 对域 commonName 的设置方法.
     */
    public void setCommonName(String commonName) {
        this.commonName = commonName;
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

    /**
     * @return String 取得域 image 的方法。
     */
    public String getImage() {
        return image;
    }

    /**
     * @param image 对域 image 的设置方法.
     */
    public void setImage(String image) {
        this.image = image;
    }

    /**
     * @return boolean 取得域 isPrescribed 的方法。
     */
    public boolean isPrescribed() {
        return isPrescribed;
    }

    /**
     * @param isPrescribed 对域 isPrescribed 的设置方法.
     */
    public void setPrescribed(boolean isPrescribed) {
        this.isPrescribed = isPrescribed;
    }

    /**
     * @return String 取得域 salePrice 的方法。
     */
    public String getSalePrice() {
        return salePrice;
    }

    /**
     * @param salePrice 对域 salePrice 的设置方法.
     */
    public void setSalePrice(String salePrice) {
        this.salePrice = salePrice;
    }

}
