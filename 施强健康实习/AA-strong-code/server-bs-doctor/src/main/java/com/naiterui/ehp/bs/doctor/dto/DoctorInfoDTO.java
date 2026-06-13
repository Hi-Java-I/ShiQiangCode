package com.naiterui.ehp.bs.doctor.dto;

public class DoctorInfoDTO {

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 姓名
     */
    private String name;

    /**
     * 职称
     */
    private String title;

    /**
     * 职称id：<code>titleId</code>
     */
    private Integer titleId;

    /**
     * 科室
     */
    private String department;

    /**
     * 医生自定义科室
     */
    private String departmentCust;

    /**
     * 医院
     */
    private String hospital;

    private String hospitalCust;

    /**
     * 认证状态,0:未认证,1:已认证,2:未通过,3:再次申请认证,4:未提交资料,5:资料不完善
     */
    private Integer status;

    /**
     * 头像
     */
    private String headUrl;


    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getTitleId() {
        return titleId;
    }

    public void setTitleId(Integer titleId) {
        this.titleId = titleId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDepartmentCust() {
        return departmentCust;
    }

    public void setDepartmentCust(String departmentCust) {
        this.departmentCust = departmentCust;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getHospitalCust() {
        return hospitalCust;
    }

    public void setHospitalCust(String hospitalCust) {
        this.hospitalCust = hospitalCust;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getHeadUrl() {
        return headUrl;
    }

    public void setHeadUrl(String headUrl) {
        this.headUrl = headUrl;
    }
}
