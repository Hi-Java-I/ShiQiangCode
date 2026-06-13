/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/**
 * 环信客户-医生信息VO
 * @author guoyongxiang
 * @since 1.0.0
 */
public class EasemobDoctorVO {

    /*
     * 医生ID
     */
    private Long id;
    /*
     * 性别
     */
    private Integer gender;
    /*
     * 医生姓名
     */
    private String name;
    /*
     * 医生职称
     */
    private Integer titleId;
    /*
     * 医生手机
     */
    private String phone;
    /*
     * 医生医院
     */
    private String hospitalName;
    /*
     * 医生科室
     */
    private String departmentName;
    /*
     * 医生所在地
     */
    private String cityName;
    /*
     * 上级类型
     */
    private Integer parentType;
    /*
     * 上级代表姓名
     */
    private String businessName;
    /*
     * 上级代表手机号
     */
    private String businessPhone;
    /*
     * 合作商
     */
    private String partnerName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getTitleId() {
        return titleId;
    }

    public void setTitleId(Integer titleId) {
        this.titleId = titleId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public Integer getParentType() {
        return parentType;
    }

    public void setParentType(Integer parentType) {
        this.parentType = parentType;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public String getBusinessPhone() {
        return businessPhone;
    }

    public void setBusinessPhone(String businessPhone) {
        this.businessPhone = businessPhone;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

}
