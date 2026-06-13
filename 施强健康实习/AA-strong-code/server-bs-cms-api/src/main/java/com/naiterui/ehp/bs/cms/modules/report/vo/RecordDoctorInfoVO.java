package com.naiterui.ehp.bs.cms.modules.report.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;

/**
 * @Auther: lw
 * @Date: 2020/8/21
 * @Description:
 */
public class RecordDoctorInfoVO {
    @Excel(name = "大区",width = 28)
    private String areaDeptName;
    @Excel(name = "办事处",orderNum = "1",width = 28)
    private String workDeptName;
    @Excel(name = "医生回回编号",orderNum = "2",width = 17)
    private Long id;
    @Excel(name = "医生姓名",orderNum = "3")
    private String docName;
    @Excel(name = "手机号",orderNum = "4",width = 17)
    private String phone;
    @Excel(name = "医院",orderNum = "5",width = 28)
    private String hosName;
    @Excel(name = "城市",orderNum = "6",width = 30)
    private String cityName;
    @Excel(name = "身份证",orderNum = "7",width = 27)
    private String number;
    @Excel(name = "职称",orderNum = "8")
    private String titleName;
    @Excel(name = "部门",orderNum = "9",width = 15)
    private String depName;
    @Excel(name = "代表",orderNum = "10")
    private String userName;
    @Excel(name = "注册时间",orderNum = "11",width = 16)
    private String createdAt;
    @Excel(name = "是否中医",orderNum = "12")
    private String pracType;
    @Excel(name = "首张中医处方时间",orderNum = "13",width = 16)
    private String cDate;
    @Excel(name = "首张西医处方时间",orderNum = "14",width = 16)
    private String xDate;
    @Excel(name = "同意备案时间",orderNum = "15",width = 16)
    private String changed_at;
    @Excel(name = "医生的一级科室",orderNum = "16",width = 16)
    private String name;


    public String getAreaDeptName() {
        return areaDeptName;
    }

    public void setAreaDeptName(String areaDeptName) {
        this.areaDeptName = areaDeptName;
    }

    public String getWorkDeptName() {
        return workDeptName;
    }

    public void setWorkDeptName(String workDeptName) {
        this.workDeptName = workDeptName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDocName() {
        return docName;
    }

    public void setDocName(String docName) {
        this.docName = docName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getHosName() {
        return hosName;
    }

    public void setHosName(String hosName) {
        this.hosName = hosName;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getTitleName() {
        return titleName;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }

    public String getDepName() {
        return depName;
    }

    public void setDepName(String depName) {
        this.depName = depName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getPracType() {
        return pracType;
    }

    public void setPracType(String pracType) {
        this.pracType = pracType;
    }

    public String getcDate() {
        return cDate;
    }

    public void setcDate(String cDate) {
        this.cDate = cDate;
    }

    public String getxDate() {
        return xDate;
    }

    public void setxDate(String xDate) {
        this.xDate = xDate;
    }

    public String getChanged_at() {
        return changed_at;
    }

    public void setChanged_at(String changed_at) {
        this.changed_at = changed_at;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}