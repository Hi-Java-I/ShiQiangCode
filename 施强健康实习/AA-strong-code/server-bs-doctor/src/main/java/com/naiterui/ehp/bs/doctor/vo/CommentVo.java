package com.naiterui.ehp.bs.doctor.vo;

/**
 * 好评
 * @Description 概述

 * @version 2015年6月24日 上午10:16:19 by chenlin
 */
public class CommentVo {

    private Long id;
    private Long patiendId;
    private Integer result;
    private Long createAt;
    // 默认全部为旧的 0旧粉丝1新粉丝
    private Integer status = 0;

    private String name;// 用户姓名
    private String remarkName;// 患者备注名
    private Integer gender;
    private Integer age;
    private String patientIcon;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPatiendId() {
        return patiendId;
    }

    public void setPatiendId(Long patiendId) {
        this.patiendId = patiendId;
    }

    public Integer getResult() {
        return result;
    }

    public void setResult(Integer result) {
        this.result = result;
    }

    public Long getCreateAt() {
        return createAt;
    }

    public void setCreateAt(Long createAt) {
        this.createAt = createAt;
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

    public String getRemarkName() {
        return remarkName;
    }

    public void setRemarkName(String remarkName) {
        this.remarkName = remarkName;
    }

}
