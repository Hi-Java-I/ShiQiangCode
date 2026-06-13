/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;

/**
 * @Description 提成信息
 */
public class CommissionVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6055851382950080567L;

    /** 商品ID */
    private long id;
    /** sku */
    private long skuId;
    /** 医生提成 */
    private double drCommission;
    /** 商代提成 */
    private double bsCommission;
    /** 购买价 */
    private int salePrice;

    /**
     * 创建CommissionVO实例
     * @throws 异常信息
     */
    public CommissionVO() {
        super();
    }

    /**
     * 创建CommissionVO实例
     * @param id
     * @param skuId
     * @param drCommission
     * @param bsCommission
     * @param salePrice
     * @throws 异常信息
     */
    public CommissionVO(long id, long skuId, double drCommission, double bsCommission, int salePrice) {
        super();
        this.id = id;
        this.skuId = skuId;
        this.drCommission = drCommission;
        this.bsCommission = bsCommission;
        this.salePrice = salePrice;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSkuId() {
        return this.skuId;
    }

    public void setSkuId(long skuId) {
        this.skuId = skuId;
    }

    public double getDrCommission() {
        return this.drCommission;
    }

    public void setDrCommission(double drCommission) {
        this.drCommission = drCommission;
    }

    public double getBsCommission() {
        return this.bsCommission;
    }

    public void setBsCommission(double bsCommission) {
        this.bsCommission = bsCommission;
    }

    public int getSalePrice() {
        return this.salePrice;
    }

    public void setSalePrice(int salePrice) {
        this.salePrice = salePrice;
    }
}
