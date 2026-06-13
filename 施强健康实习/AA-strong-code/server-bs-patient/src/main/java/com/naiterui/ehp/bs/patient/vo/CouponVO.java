package com.naiterui.ehp.bs.patient.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 优惠券VO
 * @Description 概述
 * @author Amber E-mail:E-mail地址
 * @version 2015年11月9日 上午10:02:30 by Amber
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CouponVO {
    /**
     * <优惠券类型>
     */
    private Integer couponType;
    /**
     * <优惠券金额>
     */
    private String couponValue;
    /**
     * 使用条件：<code>couponCondition</code>
     */
    private String couponCondition;
    /**
     * 有效期：<code>couponExpire</code>
     */
    private String couponExpire;

    /**
     * @return String 取得域 couponCondition 的方法。
     */
    public String getCouponCondition() {
        return couponCondition;
    }

    /**
     * @param couponCondition 对域 couponCondition 的设置方法.
     */
    public void setCouponCondition(String couponCondition) {
        this.couponCondition = couponCondition;
    }

    /**
     * @return String 取得域 couponExpire 的方法。
     */
    public String getCouponExpire() {
        return couponExpire;
    }

    /**
     * @param couponExpire 对域 couponExpire 的设置方法.
     */
    public void setCouponExpire(String couponExpire) {
        this.couponExpire = couponExpire;
    }

    /**
     * @return the couponType
     */
    public Integer getCouponType() {
        return couponType;
    }

    /**
     * @param couponType the couponType to set
     */
    public void setCouponType(Integer couponType) {
        this.couponType = couponType;
    }

    /**
     * @return the couponValue
     */
    public String getCouponValue() {
        return couponValue;
    }

    /**
     * @param couponValue the couponValue to set
     */
    public void setCouponValue(String couponValue) {
        this.couponValue = couponValue;
    }

}
