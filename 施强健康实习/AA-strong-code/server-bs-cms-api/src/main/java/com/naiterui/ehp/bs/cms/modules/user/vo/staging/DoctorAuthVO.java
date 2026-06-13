package com.naiterui.ehp.bs.cms.modules.user.vo.staging;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 获取医生认证信息
 */
@Data
@ApiModel(value = "DoctorAuthVO", description = "获取医生认证信息")
public class DoctorAuthVO implements java.io.Serializable {

    private static final long serialVersionUID = -3909612378395413217L;

    /**
     * 医生图像
     */
    @ApiModelProperty(value = "医生图像")
    private String avatar;

    /**
     * 医生证件照
     */
    @ApiModelProperty(value = "医生证件照")
    private String emcard;

    /**
     * 医生职业资格证信息拼接URL
     */
    @ApiModelProperty(value = "医生职业资格证信息拼接URL")
    private String medicalLicenseUrl;

    /**
     * 医生职业资格证信息
     */
    @ApiModelProperty(value = "医生职业资格证信息")
    private MedicalLicenseVO medicalLicense;

    public MedicalLicenseVO getMedicalLicense() {
        return medicalLicense == null ? new MedicalLicenseVO() : medicalLicense;
    }
}
