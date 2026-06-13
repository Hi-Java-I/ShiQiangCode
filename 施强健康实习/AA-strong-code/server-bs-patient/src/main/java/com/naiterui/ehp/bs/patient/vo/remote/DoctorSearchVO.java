package com.naiterui.ehp.bs.patient.vo.remote;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 搜索医生结果，医生信息VO
 * <P>File name : DoctorSearchVO.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年8月19日 </P>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorSearchVO {
    private Long id;
    private String name;
    /**
     * 当前科室id：<code>departmentId</code>
     */
    private Integer departmentId;
    /**
     * 当前科室名：<code>departmentName</code>
     */
    private String departmentName;
    /**
     * 父级城市名：<code>parentCityName</code>
     */
    private String parentCityName;
    /**
     * 好评数：<code>praiseCount</code>
     */
    private Integer praiseCount;
    /**
     * 职称：<code>title</code>
     */
    private String title;
    /**
     * 医院名：<code>hospitalName</code>
     */
    private String hospitalName;
    /**
     * 父级城市id：<code>parentCityId</code>
     */
    private Integer parentCityId;
    /**
     * 所在城市名：<code>cityName</code>
     */
    private String cityName;
    /**
     * 头像：<code>headUrl</code>
     */
    private String headUrl;
    /**
     * 专长：<code>expertise</code>
     */
    private String expertise;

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

    public String getHospitalName() {
        return this.hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    /**
     * @return Long 取得域 id 的方法。
     */
    public Long getId() {
        return this.id;
    }

    /**
     * @param id 对域 id 的设置方法.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return String 取得域 name 的方法。
     */
    public String getName() {
        return this.name;
    }

    /**
     * @param name 对域 name 的设置方法.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return Integer 取得域 departmentId 的方法。
     */
    public Integer getDepartmentId() {
        return this.departmentId;
    }

    /**
     * @param departmentId 对域 departmentId 的设置方法.
     */
    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    /**
     * @return String 取得域 departmentName 的方法。
     */
    public String getDepartmentName() {
        return this.departmentName;
    }

    /**
     * @param departmentName 对域 departmentName 的设置方法.
     */
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getParentCityName() {
        return this.parentCityName;
    }

    public void setParentCityName(String parentCityName) {
        this.parentCityName = parentCityName;
    }

    /**
     * @return String 取得域 title 的方法。
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * @param title 对域 title 的设置方法.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * @return Integer 取得域 praiseCount 的方法。
     */
    public Integer getPraiseCount() {
        return this.praiseCount;
    }

    /**
     * @param praiseCount 对域 praiseCount 的设置方法.
     */
    public void setPraiseCount(Integer praiseCount) {
        this.praiseCount = praiseCount;
    }

    /**
     * @return String 取得域 headUrl 的方法。
     */
    public String getHeadUrl() {
        return this.headUrl;
    }

    /**
     * @param headUrl 对域 headUrl 的设置方法.
     */
    public void setHeadUrl(String headUrl) {
        this.headUrl = headUrl;
    }

    /**
     * @return String 取得域 expertise 的方法。
     */
    public String getExpertise() {
        return this.expertise;
    }

    /**
     * @param expertise 对域 expertise 的设置方法.
     */
    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }

}
