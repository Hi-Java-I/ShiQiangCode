package com.naiterui.ehp.bs.patient.vo.consultactivity;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "ConsultActivityParamVO", description = "咨询信息传参")
public class ConsultActivityParamVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "咨询活动id")
    private Long consultActivityId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "用户端ip")
    private String ip;

    @ApiModelProperty(value = "性别(0:男,1:女)")
    private Integer sex;

    @ApiModelProperty(value = "出生日期(yyyy-mm-dd)")
    private String birthday;

    @ApiModelProperty(value = "咨询信息")
    private String consultMessage;

    public Long getConsultActivityId() {
        return consultActivityId;
    }

    public void setConsultActivityId(Long consultActivityId) {
        this.consultActivityId = consultActivityId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getConsultMessage() {
        return consultMessage;
    }

    public void setConsultMessage(String consultMessage) {
        this.consultMessage = consultMessage;
    }

}
