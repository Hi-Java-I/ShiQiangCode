package com.naiterui.ehp.bs.doctor.vo;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;


@ApiModel(value = "LicenseParam", description = "资质参数VO")
public class LicenseParam implements Serializable {

    private static final long serialVersionUID = 5637226411863550238L;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 医师执业证号
     */
    @ApiModelProperty(value = "医师执业证号")
    private String number;

    @ApiModelProperty(value = "医生互联网医院Id")
    private Integer agencyId;
    
    /**
     * 个人照片
     */
    @ApiModelProperty(value = "个人照片")
    private MultipartFile avatar;

    /**
     * 工作证
     */
    @ApiModelProperty(value = "工作证")
    private MultipartFile emCard;

    /**
     * 医师执业证
     */
    @ApiModelProperty(value = "医师执业证")
    private MultipartFile medical;

    /**
     * 医师执业证补充页
     */
    @ApiModelProperty(value = "医师执业证补充页")
    private MultipartFile supplyMedical;

    /**
     * 身份证号码
     */
    @ApiModelProperty(value = "身份证号码")
    private String idNumber;

    /**
     * 身份证正面照片
     */
    @ApiModelProperty(value = "身份证正面照片")
    private MultipartFile idCardUp;

    /**
     * 身份证反面照片
     */
    @ApiModelProperty(value = "身份证反面照片")
    private MultipartFile idCardDown;

    /**
     * 参数验证
     */
    public void validate() throws BusinessException {
        if (doctorId == null || doctorId == 0) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (avatar == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // NOTE: 认证流程中工作证上传、医师执业证书上传改为可选
        if (StringUtils.isNotBlank(number)) {
            number = number.replaceAll(" ", "");
            // 判断执业资格证号是否属于范围内
            if (number.length() < 1 || number.length() > 27) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR_MEDICAL_NUM);
            }
        }
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public MultipartFile getAvatar() {
        return avatar;
    }

    public void setAvatar(MultipartFile avatar) {
        this.avatar = avatar;
    }

    public MultipartFile getEmCard() {
        return emCard;
    }

    public void setEmCard(MultipartFile emCard) {
        this.emCard = emCard;
    }

    public MultipartFile getMedical() {
        return medical;
    }

    public void setMedical(MultipartFile medical) {
        this.medical = medical;
    }

    public MultipartFile getSupplyMedical() {
        return supplyMedical;
    }

    public void setSupplyMedical(MultipartFile supplyMedical) {
        this.supplyMedical = supplyMedical;
    }

    public Integer getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Integer agencyId) {
        this.agencyId = agencyId;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public MultipartFile getIdCardUp() {
        return idCardUp;
    }

    public void setIdCardUp(MultipartFile idCardUp) {
        this.idCardUp = idCardUp;
    }

    public MultipartFile getIdCardDown() {
        return idCardDown;
    }

    public void setIdCardDown(MultipartFile idCardDown) {
        this.idCardDown = idCardDown;
    }

    @Override
    public String toString() {
        return "LicenseParam{" +
                "doctorId=" + doctorId +
                ", number='" + number + '\'' +
                ", agencyId=" + agencyId +
                ", avatar=" + avatar +
                ", emCard=" + emCard +
                ", medical=" + medical +
                ", supplyMedical=" + supplyMedical +
                ", idNumber='" + idNumber + '\'' +
                ", idCardUp=" + idCardUp +
                ", idCardDown=" + idCardDown +
                '}';
    }
}
