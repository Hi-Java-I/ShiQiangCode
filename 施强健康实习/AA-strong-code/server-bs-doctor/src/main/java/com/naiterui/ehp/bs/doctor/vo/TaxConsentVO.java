package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel(value = "TaxConsentVO", description = "银川备案医生缴税 '同意' VO")
public class TaxConsentVO implements Serializable {

    private static final long serialVersionUID = 5545018479558759871L;

    /** 是否有完整身份证信息 0:没有 1:有 */
    public static final int ID_CARD_YES = 1;

    /** 是否有完整身份证信息 0:没有 1:有 */
    public static final int ID_CARD_NOT = 0;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 身份证信息是否缺失 0:没有 1:有
     */
    @ApiModelProperty(value = "身份证信息是否缺失 0:没有 1:有")
    private Integer idCardStatus;

    public TaxConsentVO(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getIdCardStatus() {
        return idCardStatus;
    }

    public void setIdCardStatus(Integer idCardStatus) {
        this.idCardStatus = idCardStatus;
    }

}
