package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * DrSaleCommission entity. @author MyEclipse Persistence Tools
 */
public class SaleCommissionVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5305484292824653353L;
    // Fields

    private Integer id;
    private Long doctorId;
    private Long pid;
    private Long skuId;
    private String name;
    private Integer salePrice;
    private Integer doctorPrice;
    private Integer drPoint;
    private Integer bsPoint;
    private Double drPointRate;
    private Double bsPointRate;
    private Integer quantity;
    private Long orderId;
    private String orderSN;
    private Integer status;
    private Long recomId;
    private String receiveRecomIds;
    private Date createdAt;
    private Date changedAt;

    /**
     * 创建SaleCommission实例
     * @throws 异常信息
     */
    public SaleCommissionVO() {
        super();
    }

    /** full constructor */
    public SaleCommissionVO(Long pid, Long skuId, String name, Integer salePrice, Integer doctorPrice, Double drPointRate, Double bsPointRate,
            Integer quantity, Long orderId, String orderSN, Integer status, Long recomId, String receiveRecomIds) {
        this.pid = pid;
        this.skuId = skuId;
        this.name = name;
        this.salePrice = salePrice;
        this.doctorPrice = doctorPrice;
        this.drPointRate = drPointRate;
        this.bsPointRate = bsPointRate;
        this.quantity = quantity;
        this.orderId = orderId;
        this.orderSN = orderSN;
        this.status = status;
        this.recomId = recomId;
        this.receiveRecomIds = receiveRecomIds;
        this.createdAt = new Date();
        this.changedAt = new Date();
    }

    // Property accessors
    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPid() {
        return this.pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public Long getSkuId() {
        return this.skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getSalePrice() {
        return this.salePrice;
    }

    public void setSalePrice(Integer salePrice) {
        this.salePrice = salePrice;
    }

    public Integer getDoctorPrice() {
        return doctorPrice;
    }

    public void setDoctorPrice(Integer doctorPrice) {
        this.doctorPrice = doctorPrice;
    }

    public Double getBsPointRate() {
        return this.bsPointRate;
    }

    public void setBsPointRate(Double bsPointRate) {
        this.bsPointRate = bsPointRate;
    }

    public Double getDrPointRate() {
        return this.drPointRate;
    }

    public void setDrPointRate(Double drPointRate) {
        this.drPointRate = drPointRate;
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Long getOrderId() {
        return this.orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderSN() {
        return orderSN;
    }

    public void setOrderSN(String orderSN) {
        this.orderSN = orderSN;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getRecomId() {
        return this.recomId;
    }

    public void setRecomId(Long recomId) {
        this.recomId = recomId;
    }

    public String getReceiveRecomIds() {
        return this.receiveRecomIds;
    }

    public void setReceiveRecomIds(String receiveRecomIds) {
        this.receiveRecomIds = receiveRecomIds;
    }

    public Date getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    public Integer getDrPoint() {
        return drPoint;
    }

    public void setDrPoint(Integer drPoint) {
        this.drPoint = drPoint;
    }

    public Integer getBsPoint() {
        return bsPoint;
    }

    public void setBsPoint(Integer bsPoint) {
        this.bsPoint = bsPoint;
    }
}