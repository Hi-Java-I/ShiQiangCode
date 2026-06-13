package com.naiterui.ehp.bs.patient.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <P>功能描述 : 前段页面需要的结构 </P>
 * <P>File name : DrCustomChargeVO </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017/3/30 下午6:09</P>
 */
@ApiModel(value = "DrCustomChargeVO", description = "自定义服务")
public class DrCustomChargeVO implements java.io.Serializable {

    /**
     * 个性化收费ID
     */
    @ApiModelProperty(value = "个性化收费ID")
    private Long id;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long doctorId;

    /**
     * 医生名称
     */
    @ApiModelProperty(value = "医生姓名")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String doctorName;

    /**
     * 订单号
     */
    @ApiModelProperty(value = "订单号")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String orderSn;

    /**
     * 医生头像地址
     */
    @ApiModelProperty(value = "医生头像地址")
    private String doctorHeadUrl;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long patientId;

    /**
     * 产品名称
     */
    @ApiModelProperty(value = "产品名称")
    private String productName;

    /**
     * 产品价格
     */
    @ApiModelProperty(value = "产品价格")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long price;

    /**
     * 产品简介
     */
    @ApiModelProperty(value = "产品简介")
    private String synopsis;

    /**
     * 自定义服务购买状态，1：未购买，2：已购买
     */
    @ApiModelProperty(value = "订单支付状态", allowableValues = "自定义服务购买状态，1：未购买，2：已购买")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer status;

    /**
     * 订单开始时间
     */
    @JsonFormat(pattern = "yyyyMMddHHmmss", timezone = "GMT+8")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Date orderStartTime;

    /**
     * 订单结束时间
     */
    @JsonFormat(pattern = "yyyyMMddHHmmss", timezone = "GMT+8")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Date orderEndTime;

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getOrderSn() {
        return this.orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public String getDoctorHeadUrl() {
        return this.doctorHeadUrl;
    }

    public void setDoctorHeadUrl(String doctorHeadUrl) {
        this.doctorHeadUrl = doctorHeadUrl;
    }

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getProductName() {
        return this.productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Long getPrice() {
        return this.price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }

    public String getSynopsis() {
        return this.synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getDoctorName() {
        return this.doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Date getOrderStartTime() {
        return this.orderStartTime;
    }

    public void setOrderStartTime(Date orderStartTime) {
        this.orderStartTime = orderStartTime;
    }

    public Date getOrderEndTime() {
        return this.orderEndTime;
    }

    public void setOrderEndTime(Date orderEndTime) {
        this.orderEndTime = orderEndTime;
    }

    @Override
    public String toString() {
        return "DrCustomChargeVO{" + "id=" + this.id + ", doctorId=" + this.doctorId + ", doctorName='" + this.doctorName + '\'' + ", orderSn='"
                + this.orderSn + '\'' + ", doctorHeadUrl='" + this.doctorHeadUrl + '\'' + ", patientId=" + this.patientId + ", productName='"
                + this.productName + '\'' + ", price=" + this.price + ", synopsis='" + this.synopsis + '\'' + ", status=" + this.status
                + ", orderStartTime=" + this.orderStartTime + ", orderEndTime=" + this.orderEndTime + '}';
    }
}
