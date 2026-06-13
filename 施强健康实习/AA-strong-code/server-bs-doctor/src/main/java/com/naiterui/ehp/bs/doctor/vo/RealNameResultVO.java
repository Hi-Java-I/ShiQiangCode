package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel(value = "RealNameResultVO", description = "医生实名认证结果VO")
public class RealNameResultVO implements Serializable{

    private static final long serialVersionUID = -4396666768668564918L;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "校验结果")
    private String checkResult;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getCheckResult() {
        return checkResult;
    }

    public void setCheckResult(String checkResult) {
        this.checkResult = checkResult;
    }

    @Override
    public String toString() {
        return "RealNameResultVO{" + "doctorId=" + doctorId + ", checkResult='" + checkResult + '\'' + '}';
    }
}
