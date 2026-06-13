package com.naiterui.ehp.bs.patient.vo.b2c;

import java.io.Serializable;

/**
 * b2c领券参数
 * @author Amber
 * @since 1.0.0
 */
public class ReciveCouponParams implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7424963873052983850L;
    /**
     * 患者id：<code>patientId</code>
     */
    private Long patientId;
    /**
     * code：<code>couponCode</code>
     */
    private String couponCode;
    /**
     * 数量：<code>quantity</code>
     */
    private Integer quantity;

    /**
     * @return Long 取得域 patientId 的方法。
     */
    public Long getPatientId() {
        return patientId;
    }

    /**
     * @param patientId 对域 patientId 的设置方法.
     */
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    /**
     * @return String 取得域 couponCode 的方法。
     */
    public String getCouponCode() {
        return couponCode;
    }

    /**
     * @param couponCode 对域 couponCode 的设置方法.
     */
    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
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
