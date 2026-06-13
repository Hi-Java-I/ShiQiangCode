package com.naiterui.ehp.bs.recommend.vo.bs;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author fangguanhong
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CmsB2cOrderDetailVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -4380664054529347345L;
    @JsonProperty
    private Long id;
    @JsonProperty("user_id")
    private String userId;
    @JsonProperty
    private String mobile;
    @JsonProperty("order_sn")
    private String orderSn;
    @JsonProperty("total_fee")
    private String totalFee;
    @JsonProperty("pay_amount")
    private String payAmount;
    @JsonProperty("payment_method")
    private String paymentMethod;
    @JsonProperty("created_time")
    private String createdTime;
    @JsonProperty("order_status")
    private String orderStatus;
    @JsonProperty("pay_status")
    private String payStatus;
    @JsonProperty("shipping_status")
    private String shippingStatus;
    @JsonProperty
    private String source;
    @JsonProperty("push_gy")
    private String pushGy;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserId() {
        return this.userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMobile() {
        return this.mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getOrderSn() {
        return this.orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public String getTotalFee() {
        return this.totalFee;
    }

    public void setTotalFee(String totalFee) {
        this.totalFee = totalFee;
    }

    public String getPayAmount() {
        return this.payAmount;
    }

    public void setPayAmount(String payAmount) {
        this.payAmount = payAmount;
    }

    public String getPaymentMethod() {
        return this.paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCreatedTime() {
        return this.createdTime;
    }

    public void setCreatedTime(String createdTime) {
        this.createdTime = createdTime;
    }

    public String getOrderStatus() {
        return this.orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPayStatus() {
        return this.payStatus;
    }

    public void setPayStatus(String payStatus) {
        this.payStatus = payStatus;
    }

    public String getShippingStatus() {
        return this.shippingStatus;
    }

    public void setShippingStatus(String shippingStatus) {
        this.shippingStatus = shippingStatus;
    }

    public String getSource() {
        return this.source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getPushGy() {
        return this.pushGy;
    }

    public void setPushGy(String pushGy) {
        this.pushGy = pushGy;
    }
}
