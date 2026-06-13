package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * CDSS使用权天数VO
 * @author wangchuan
 * @since V2.18.0
 */
@ApiModel(value = "CDSSDaysVO", description = "CDSS使用权天数VO")
public class CDSSDaysVO implements Serializable{
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -3242977314126803899L;

    /** 使用权是否到期：否 */
    public static final Integer IS_EXPIRED_FALSE = 0;
    /** 使用权是否到期：是 */
    public static final Integer IS_EXPIRED_TRUE = 1;

    /** 医生ID */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /** 剩余天数描述 */
    @ApiModelProperty(value = "剩余天数描述 ")
    private String remainDaysDesc;

    /** 使用权是否到期：0.否 1.是 */
    @ApiModelProperty(value = "使用权是否到期：0.否 1.是")
    private Integer expired;

    public String getRemainDaysDesc() {
        return remainDaysDesc;
    }

    public void setRemainDaysDesc(String remainDaysDesc) {
        this.remainDaysDesc = remainDaysDesc;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getExpired() {
        return expired;
    }

    public void setExpired(Integer expired) {
        this.expired = expired;
    }
}
