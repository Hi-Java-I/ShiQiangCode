package com.naiterui.ehp.bs.doctor.vo.param;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 搜索药品列表入参
 * @author : linhf
 * @Date : 2017年6月9日 下午10:34:34
 */
@ApiModel(value = "MedicationParam", description = "搜索药品相关入参")
public class MedicationSearchVO implements Serializable {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    /** 医生ID */
    @ApiModelProperty(value = "商品ID", required = true, dataType = "long")
    private Long doctorId;
    /** 搜索关键字 */
    @ApiModelProperty(value = "搜索关键字", required = false, dataType = "String")
    private String key;
    /** 排序字段 */
    @ApiModelProperty(value = "排序字段服务器有默认排序字段售价: salePrice、销量:saleNum、商品指数:sortedBy、门诊医生时字段售价:doctorPrice、门诊医生时商品指数:marketPoint", required = false,
            dataType = "String")
    private String orderBy;
    /** 排序方式，服务器有默认排序方式(0:升序,1:倒序) */
    @ApiModelProperty(value = "排序方式，服务器有默认排序方式(0:升序,1:倒序)", required = false, dataType = "String")
    private String order;
    /** 搜索Id */
    @ApiModelProperty(value = "搜索Id", required = false, dataType = "long")
    private String searchId;
    /** 一级目录 */
    @ApiModelProperty(value = "一级目录", required = false, dataType = "long")
    private String firTitle;
    /** 二级目录 */
    @ApiModelProperty(value = "二级目录", required = false, dataType = "long")
    private String secTitle;
    /** 患者ID */
    @ApiModelProperty(value = "患者ID", required = false, dataType = "long")
    private Long patientId;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getOrderBy() {
        return orderBy;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    public String getOrder() {
        return order;
    }

    public void setOrder(String order) {
        this.order = order;
    }

    public String getSearchId() {
        return searchId;
    }

    public void setSearchId(String searchId) {
        this.searchId = searchId;
    }

    public String getFirTitle() {
        return firTitle;
    }

    public void setFirTitle(String firTitle) {
        this.firTitle = firTitle;
    }

    public String getSecTitle() {
        return secTitle;
    }

    public void setSecTitle(String secTitle) {
        this.secTitle = secTitle;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

}
