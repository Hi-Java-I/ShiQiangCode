package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.IdcardUtils;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/**
 * 备案参数VO
 */
@Slf4j
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "RecordParamVO", description = "备案参数VO")
@Data
public class RecordParamVO implements Serializable {

    private static final long serialVersionUID = -1257115796166451298L;

    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;


    @ApiModelProperty(value = "身份证姓名")
    private String idName;

    /**
     * 身份证号码
     */
    @ApiModelProperty(value = "身份证号码")
    private String idNumber;


    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer idType;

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
     * 职称证书
     */
    @ApiModelProperty(value = "职称证书")
    private MultipartFile titleCertificate;

    /**
     * 医师资格证
     */
    @ApiModelProperty(value = "医师资格证")
    private MultipartFile qualification;

    /**
     * 医师资格证编号
     */
    @ApiModelProperty(value = "医师资格证编号")
    private String quaNumber;

    /**
     * 医师资格证补充页
     */
    @ApiModelProperty(value = "医师资格证补充页")
    private MultipartFile supplyQualification;


    private Boolean ocr = Boolean.FALSE;

    @ApiModelProperty(value = "身份证有效开始时间")
    private Date identityCardValidStartTime;

    @ApiModelProperty(value = "身份证有效到期时间")
    private Date identityCardValidEndTime;

    @ApiModelProperty(value = "身份证上传标识 0-不上传 1-上传")
    private Integer identityCardVerify;

    public boolean isFace() {
        return !new Integer(0).equals(identityCardVerify);
    }
    /**
     * 参数校验
     */
    public void validate(boolean isAll, Integer titleId) throws BusinessException {

        if (doctorId == null || doctorId == 0) {
            log.error("申请备案doctorId为空:{}", doctorId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        
        //NOTE: 备案流程中职称证书上传改为可选
        if (isAll) {
            if (StringUtils.isAnyBlank(idNumber, quaNumber) || idCardUp == null || idCardDown == null || (qualification == null && supplyQualification == null)) {
                log.error("申请备案证件信息存在空值doctorId:{}, idNumber:{}, quaNumber:{}", doctorId, idNumber, quaNumber);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        } else {
            if (StringUtils.isAllEmpty(idNumber, quaNumber) && idCardUp == null && idCardDown == null
                    && qualification == null
                    && supplyQualification == null) {
                log.error("申请备案必填证件信息为空doctorId:{}, idNumber:{}, quaNumber:{}", doctorId, idNumber, quaNumber);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }

        if (StringUtils.isNotBlank(idNumber)) {
            if (idNumber.length() == 18 && idNumber.toUpperCase().endsWith("*")) {
                idNumber = idNumber.substring(0, 17) + "X";
            }
            // 校验身份证
            if (!IdcardUtils.validateCard(idNumber)) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR_ID_CARD_NUM);
            }
        }

        if (StringUtils.isNotBlank(quaNumber)) {
            quaNumber = quaNumber.replaceAll(" ", "");
            // 判断执业资格证号是否属于范围内
            if (quaNumber.length() != 24 && quaNumber.length() != 27) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR_MEDICAL_NUM);
            }
        }

    }


    /**
     * 新接口校验
     * @param isAll
     * @param titleId
     * @throws BusinessException
     */
    public void validateOcr(boolean isAll, Integer titleId) throws BusinessException {

        if (doctorId == null || doctorId == 0) {
            log.error("申请备案OCR doctorId为空:{}", doctorId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        //NOTE: 备案流程中职称证书上传改为可选
        if (isAll) {
            if (idCardUp == null || idCardDown == null || (qualification == null && supplyQualification == null)) {
                log.error("申请备案OCR证件信息存在空值doctorId:{},  quaNumber:{}", doctorId,  quaNumber);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        } else {
            if (StringUtils.isAllEmpty(idNumber, quaNumber) && idCardUp == null && idCardDown == null
                    && qualification == null
                    && supplyQualification == null) {
                log.error("申请备案OCR必填证件信息为空doctorId:{}, idNumber:{}, quaNumber:{}", doctorId, idNumber, quaNumber);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }

        //新增校验
        if (Objects.isNull(idType)){
            throw new BusinessException(ExceptionCodes.ID_TYPE_ERROR, "请选择证件类型");
        }
        //港澳台 证件号必填
        if (Objects.equals(Licence.SUB_TYPE_HONG_KONG_MACAO_TAIWAN, idType)){
            if (StringUtils.isBlank(idNumber)){
                throw new BusinessException(ExceptionCodes.ID_CARD_ERROR, "请输入证件号");
            }
        }else {
            if (Objects.isNull(idCardUp) || Objects.isNull(idCardDown)){
                throw new BusinessException(ExceptionCodes.ID_CARD_IMAGE_ERROR, "请上传身份证正、反面照片");
            }
        }

        if (StringUtils.isNotBlank(idNumber)) {
            if (idNumber.length() == 18 && idNumber.toUpperCase().endsWith("*")) {
                idNumber = idNumber.substring(0, 17) + "X";
            }
            // 校验身份证
            if (!IdcardUtils.validateCard(idNumber)) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR_ID_CARD_NUM);
            }
        }

        if (StringUtils.isNotBlank(quaNumber)) {
            quaNumber = quaNumber.replaceAll(" ", "");
            // 判断执业资格证号是否属于范围内
            if (quaNumber.length() != 24 && quaNumber.length() != 27) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR_MEDICAL_NUM);
            }
        }

    }

    public void setIdNumber(String idNumber) {
        this.idNumber = StringUtils.isNotBlank(idNumber) ? idNumber.toUpperCase() : idNumber;
    }
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
