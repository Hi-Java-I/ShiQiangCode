package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "DrCustomCommonChargeVO", description = "医生自定义常用服务 VO")
public class DrCustomCommonChargeVO {

    @ApiModelProperty(value = "自定义常用服务id")
    private Long id;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 产品名称
     */
    @ApiModelProperty(value = "产品名称")
    private String productName;

    /**
     * 产品价格
     */
    @ApiModelProperty(value = "产品价格")
    private Long price;

    /**
     * 产品简介
     */
    @ApiModelProperty(value = "产品简介")
    private String synopsis;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "DrCustomCommonChargeVO [id=" + id + ", doctorId=" + doctorId + ", productName=" + productName + ", price=" + price + ", synopsis="
                + synopsis + "]";
    }

}
