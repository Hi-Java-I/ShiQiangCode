package com.naiterui.ehp.bs.patient.vo.account;

import java.io.Serializable;

/**
 * 支付信息VO
 * @author Amber
 * @since 1.0.0
 */
public class PayInfoVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6475696201243403125L;
    /**
     * 状态描述：<code>status</code>
     */
    private String status;
    /**
     * 支付方式 0：未知；1：余额支付；2：第三方支付；3：组合支付：<code>payType</code>
     */
    private Integer payType;
    /**
     * 第三方类型 0：未知； 1：微信：<code>thirdType</code>
     */
    private Integer thirdType;
    /**
     * 余额支付金额：<code>balancePay</code>
     */
    private Integer balancePay;
    /**
     * 第三方支付金额：<code>thirdPay</code>
     */
    private Integer thirdPay;

    /**
     * @return String 取得域 status 的方法。
     */
    public String getStatus() {
        return status;
    }

    /**
     * @param status 对域 status 的设置方法.
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * @return Integer 取得域 payType 的方法。
     */
    public Integer getPayType() {
        return payType;
    }

    /**
     * @param payType 对域 payType 的设置方法.
     */
    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    /**
     * @return Integer 取得域 thirdType 的方法。
     */
    public Integer getThirdType() {
        return thirdType;
    }

    /**
     * @param thirdType 对域 thirdType 的设置方法.
     */
    public void setThirdType(Integer thirdType) {
        this.thirdType = thirdType;
    }

    /**
     * @return Integer 取得域 balancePay 的方法。
     */
    public Integer getBalancePay() {
        return balancePay;
    }

    /**
     * @param balancePay 对域 balancePay 的设置方法.
     */
    public void setBalancePay(Integer balancePay) {
        this.balancePay = balancePay;
    }

    /**
     * @return Integer 取得域 thirdPay 的方法。
     */
    public Integer getThirdPay() {
        return thirdPay;
    }

    /**
     * @param thirdPay 对域 thirdPay 的设置方法.
     */
    public void setThirdPay(Integer thirdPay) {
        this.thirdPay = thirdPay;
    }

}
