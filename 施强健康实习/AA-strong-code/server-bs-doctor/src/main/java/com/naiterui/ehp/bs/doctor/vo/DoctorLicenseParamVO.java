package com.naiterui.ehp.bs.doctor.vo;

import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author YongYang
 * @since 1.0.0
 */
@ApiModel(value = "DoctorLicenseParamVO", description = "医生执业证信息VO")
public class DoctorLicenseParamVO implements java.io.Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -4115484752042070144L;

    /**
     * 医师执业证类型 新版本
     */
    public static final int VERSION_TYPE_NEW = 1;

    /**
     * 医师执业证类型 旧版本
     */
    public static final int VERSION_TYPE_OLD = 2;


    /**
     * 医师执业证号
     */
    @ApiModelProperty(value = "医师执业证号")
    private String number;

    /**
     * 医师执业证(1:新版,2:旧版本)
     */
    @ApiModelProperty(value = "医师执业证类型(1:新版,2:旧版本)")
    private Integer licenseType;

    /**
     * 医师执业证(如果是旧版本的话,此字段是照片页,如果是新版本的话,使用此字段上传)
     */
    @ApiModelProperty(value = "医师执业证(如果是旧版本的话,此字段是照片页,如果是新版本的话,使用此字段上传)")
    private MultipartFile licensePhotoPage;

    /**
     * 旧版本医师资格证书信息页
     */
    @ApiModelProperty(value = "旧版本医师执业证信息页")
    private MultipartFile licenseInfoPage;


    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public Integer getLicenseType() {
        return licenseType;
    }

    public void setLicenseType(Integer licenseType) {
        this.licenseType = licenseType;
    }

    public MultipartFile getLicensePhotoPage() {
        return licensePhotoPage;
    }

    public void setLicensePhotoPage(MultipartFile licensePhotoPage) {
        this.licensePhotoPage = licensePhotoPage;
    }

    public MultipartFile getLicenseInfoPage() {
        return licenseInfoPage;
    }

    public void setLicenseInfoPage(MultipartFile licenseInfoPage) {
        this.licenseInfoPage = licenseInfoPage;
    }

    @Override
    public String toString() {
        return "DoctorLicenseParamVO [number=" + number + ", licenseType=" + licenseType + ", licensePhotoPage=" + licensePhotoPage
                + ", licenseInfoPage=" + licenseInfoPage + "]";
    }

}
