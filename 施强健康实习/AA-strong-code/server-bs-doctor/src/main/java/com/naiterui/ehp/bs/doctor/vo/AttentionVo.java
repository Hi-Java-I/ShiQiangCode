package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

/**
 * 粉丝列表
 * 
 * @Description 概述

 * @version 2015年6月23日 下午4:38:46 by chenlin
 */
public class AttentionVo implements Serializable {

    private static final long serialVersionUID = 2259149553237849430L;
    private Long patientId;
    private String patientIcon;
    private String name;
    //默认全部为旧的 0旧粉丝1新粉丝
    private Integer status = 0;
    private Integer gender;
    private Integer age;
    private Long createdAt;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientIcon() {
        return patientIcon;
    }

    public void setPatientIcon(String patientIcon) {
        this.patientIcon = patientIcon;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

}
