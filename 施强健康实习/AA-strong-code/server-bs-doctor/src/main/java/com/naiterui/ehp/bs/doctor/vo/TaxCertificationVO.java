package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * @author Administrator
 */
@ApiModel(value = "TaxCertificationVO", description = "医生缴税信息认证VO")
public class TaxCertificationVO  implements Serializable{

    private static final long serialVersionUID = -8529789475168734623L;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生姓名")
    private String name;

    @ApiModelProperty(value = "医生身份证号码")
    private String idNo;

    @ApiModelProperty(value = "审核失败原因")
    private String failureReason;

    @ApiModelProperty(value = "审核状态(0,未审核;1,审核中；2,审核通过;3,审核失败)")
    private Integer taxStatus;

    @ApiModelProperty(value = "医生身份证正面照片地址")
    private String frontUrl;

    @ApiModelProperty(value = "医生身份证反面照片地址")
    private String backUrl;


    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIdNo() {
        return idNo;
    }

    public void setIdNo(String idNo) {
        this.idNo = idNo;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }


    public Integer getTaxStatus() {
        return taxStatus;
    }

    public void setTaxStatus(Integer taxStatus) {
        this.taxStatus = taxStatus;
    }

    public String getFrontUrl() {
        return frontUrl;
    }

    public void setFrontUrl(String frontUrl) {
        this.frontUrl = frontUrl;
    }

    public String getBackUrl() {
        return backUrl;
    }

    public void setBackUrl(String backUrl) {
        this.backUrl = backUrl;
    }

    @Override
    public String toString() {
        return "TaxCertificationVO{" + "doctorId=" + doctorId + ", name='" + name + '\'' + ", idNo='" + idNo + '\'' + ", failureReason='"
                + failureReason + '\'' + ", taxStatus=" + taxStatus + ", frontUrl='" + frontUrl + '\'' + ", backUrl='" + backUrl + '\'' + '}';
    }
}
