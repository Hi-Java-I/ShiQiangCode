/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/**
 * 环信客户信息VO
 * @author guoyongxiang
 * @since 1.0.0
 */
public class EasemobCustomerInfoVO {

    /*
     * 医生ID
     */
    private Long doctorId;
    /*
     * 性别
     */
    private String gender;
    /*
     * 医生姓名
     */
    private String doctorName;
    /*
     * 医生职称
     */
    private String title;
    /*
     * 医生手机
     */
    private String phone;
    /*
     * 医生医院
     */
    private String hospital;
    /*
     * 医生科室
     */
    private String department;
    /*
     * 医生所在地
     */
    private String cityName;
    /*
     * 上级姓名
     */
    private String parentName;
    /*
     * 上级手机号
     */
    private String parentPhone;
    /*
     * 上级代表区域
     */
    private String businessArea;
    /*
     * 合作公司
     */
    private String partnerName;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getParentPhone() {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }

    public String getBusinessArea() {
        return businessArea;
    }

    public void setBusinessArea(String businessArea) {
        this.businessArea = businessArea;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

}
