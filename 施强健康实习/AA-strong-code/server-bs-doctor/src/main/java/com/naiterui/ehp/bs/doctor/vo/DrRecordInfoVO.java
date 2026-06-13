package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 医生备案信息查看 vo
 * @author 王泽浩
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "DrRecordInfoVO", description = "医生备案信息查看 vo")
public class DrRecordInfoVO implements java.io.Serializable {
    private static final long serialVersionUID = -8391574352174666290L;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 身份证信息
     */
    @ApiModelProperty(value = "身份证信息")
    private IdCardVO idCard;

    /**
     * 备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败
     */
    @ApiModelProperty(value = "备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败")
    private Integer recordStatus;


    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer idType;

    /**
     * 医师资格证
     */
    @ApiModelProperty(value = "医师资格证")
    private QualificationCertificateVO qualificationCertificate;

    /**
     * 职称证书
     */
    @ApiModelProperty(value = "职称证书")
    private String titleCertificateUrl;
    /**
     * 医生执业证相关信息
     */
    @ApiModelProperty(value = "医生执业证相关信息")
    private MedicalLicenseVO medicalLicenseVO;

    @ApiModelProperty(value = "身份证上传标识 0-不上传 1-上传")
    private Integer identityCardVerify;

    @ApiModelProperty(value = "职业类型")
    private Integer careerType;

    @ApiModelProperty(value = "职业")
    private String careerName;


    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public IdCardVO getIdCard() {
        return idCard;
    }

    public void setIdCard(IdCardVO idCard) {
        this.idCard = idCard;
    }

    public QualificationCertificateVO getQualificationCertificate() {
        return qualificationCertificate;
    }

    public void setQualificationCertificate(QualificationCertificateVO qualificationCertificate) {
        this.qualificationCertificate = qualificationCertificate;
    }

    public String getTitleCertificateUrl() {
        return titleCertificateUrl;
    }

    public void setTitleCertificateUrl(String titleCertificateUrl) {
        this.titleCertificateUrl = titleCertificateUrl;
    }

    public MedicalLicenseVO getMedicalLicenseVO() {
        return medicalLicenseVO;
    }

    public void setMedicalLicenseVO(MedicalLicenseVO medicalLicenseVO) {
        this.medicalLicenseVO = medicalLicenseVO;
    }

    public Integer getCareerType() {
        return careerType;
    }

    public void setCareerType(Integer careerType) {
        this.careerType = careerType;
    }

    public String getCareerName() {
        return careerName;
    }

    public void setCareerName(String careerName) {
        this.careerName = careerName;
    }

    @Override
    public String toString() {
        return "DrRecordInfoVO [doctorId=" + doctorId + ", idCard=" + idCard + ", qualificationCertificate=" + qualificationCertificate
                + ", titleCertificateUrl=" + titleCertificateUrl + ", medicalLicenseVO=" + medicalLicenseVO + "]";
    }
}
