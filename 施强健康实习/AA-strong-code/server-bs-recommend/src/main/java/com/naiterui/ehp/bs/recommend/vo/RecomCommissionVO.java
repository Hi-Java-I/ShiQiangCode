package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;



public class RecomCommissionVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 393207717612813786L;

    private Long skuId;

    private Integer doctorSalePrice;

    private String saleCommission;

    private String marketPoint;

    /** 是否诊所医生0:非诊所医生订单,1:诊所医生订单 */
    private Integer clinic;

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public Integer getDoctorSalePrice() {
        return doctorSalePrice;
    }

    public void setDoctorSalePrice(Integer doctorSalePrice) {
        this.doctorSalePrice = doctorSalePrice;
    }

    public String getSaleCommission() {
        return saleCommission;
    }

    public void setSaleCommission(String saleCommission) {
        this.saleCommission = saleCommission;
    }

    public String getMarketPoint() {
        return marketPoint;
    }

    public Integer getClinic() {
        return clinic;
    }

    public void setMarketPoint(String marketPoint) {
        this.marketPoint = marketPoint;
    }

    public void setClinic(Integer clinic) {
        this.clinic = clinic;
    }


    @Override
    public String toString() {
        return "RecomCommissionVO [skuId=" + skuId + ", doctorSalePrice=" + doctorSalePrice + ", saleCommission=" + saleCommission + ", marketPoint="
                + marketPoint + ", clinic=" + clinic + "]";
    }

}
