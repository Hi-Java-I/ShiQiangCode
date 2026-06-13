/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/** 
 * @Description 搜索医生VO
 */
public class SearchDoctorVO {

    /** 医生ID */
    private Long id;
    /** 医生名 */
    private String name;
    /** 头像 */
    private String headUrl;
    /** 职称 */
    private String title;
    /** 擅长 */
    private String expertise;
    /** 科室ID */
    private Integer departmentId;
    /** 科室名 */
    private String departmentName;
    /** 医院名 */
    private String hospitalName;
    /** 城市名 */
    private String cityName;
    /** 父级城市ID */
    private Integer parentCityId;
    /** 父级城市名 */
    private String parentCityName;
    /** 好评数 */
    private int praiseCount;
    /** 父级科室ID */
    private int parentDepartmentId;
    
    public Long getId() {
        return this.id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getName() {
        return this.name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getHeadUrl() {
        return this.headUrl;
    }
    public void setHeadUrl(String headUrl) {
        this.headUrl = headUrl;
    }
    public String getTitle() {
        return this.title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getExpertise() {
        return this.expertise;
    }
    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }
    public Integer getDepartmentId() {
        return this.departmentId;
    }
    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }
    public String getDepartmentName() {
        return this.departmentName;
    }
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
    public String getHospitalName() {
        return this.hospitalName;
    }
    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }
    public String getCityName() {
        return this.cityName;
    }
    public void setCityName(String cityName) {
        this.cityName = cityName;
    }
    public Integer getParentCityId() {
        return this.parentCityId;
    }
    public void setParentCityId(Integer parentCityId) {
        this.parentCityId = parentCityId;
    }
    public String getParentCityName() {
        return this.parentCityName;
    }
    public void setParentCityName(String parentCityName) {
        this.parentCityName = parentCityName;
    }
    public int getPraiseCount() {
        return this.praiseCount;
    }
    public void setPraiseCount(int praiseCount) {
        this.praiseCount = praiseCount;
    }
    public int getParentDepartmentId() {
        return this.parentDepartmentId;
    }
    public void setParentDepartmentId(int parentDepartmentId) {
        this.parentDepartmentId = parentDepartmentId;
    }
}
