package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * <P>功能描述 : 前段页面需要的结构 </P>
 * <P>File name : DrCustomChargeVo </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017/3/30 下午6:09</P>
 */
public class DrCustomChargeVo implements java.io.Serializable {

    /**
     * 个性化收费ID
     */
    private Long id;

    /**
     * 医生ID
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long doctorId;

    /**
     * 医生名称
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String doctorName;

    /**
     * 订单号
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String orderSn;

    /**
     * 医生头像地址
     */
    private String doctorHeadUrl;

    /**
     * 患者ID
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long patientId;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 产品价格
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long price;

    /**
     * 产品简介
     */
    private String synopsis;

    /**
     * 格式化后的钱
     */
    private String money;

    /**
     * 订单支付状态 1:待支付，2:已支付，3：支付失败
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getOrderSn() {
        return orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public String getDoctorHeadUrl() {
        return doctorHeadUrl;
    }

    public void setDoctorHeadUrl(String doctorHeadUrl) {
        this.doctorHeadUrl = doctorHeadUrl;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getMoney() {
        return money;
    }

    public void setMoney(String money) {
        this.money = money;
    }
}
