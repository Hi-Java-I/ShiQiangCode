package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
public class EmployComExcelDTO implements Serializable{
    private static final long serialVersionUID = -2616804322748666886L;
    
    @ExcelProperty(value = "区域", index = 0)
    private String egion;

    @ExcelIgnore
    private Long doctorId;

    @ExcelIgnore
    private Long recordStatus;
    
    @ExcelProperty(value = "代表", index = 1)
    private String repreName;

    @ColumnWidth(25)
    @ExcelProperty(value = "单位", index = 2)
    private String unitName;

    @ColumnWidth(15)
    @ExcelProperty(value = "员工", index = 3)
    private String employName;

    @ExcelProperty(value = "省份", index = 4)
    private String proviceName;

    @ExcelProperty(value = "城市", index = 5)
    private String cityName;

    public String getEgion() {
        return egion;
    }

    public EmployComExcelDTO setEgion(String egion) {
        this.egion = egion;
        return this;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(Long recordStatus) {
        this.recordStatus = recordStatus;
    }

    public String getRepreName() {
        return repreName;
    }

    public EmployComExcelDTO setRepreName(String repreName) {
        this.repreName = repreName;
        return this;
    }

    public String getUnitName() {
        return unitName;
    }

    public EmployComExcelDTO setUnitName(String unitName) {
        this.unitName = unitName;
        return this;
    }

    public String getEmployName() {
        return employName;
    }

    public EmployComExcelDTO setEmployName(String employName) {
        this.employName = employName;
        return this;
    }

    public String getProviceName() {
        return proviceName;
    }

    public EmployComExcelDTO setProviceName(String proviceName) {
        this.proviceName = proviceName;
        return this;
    }

    public String getCityName() {
        return cityName;
    }

    public EmployComExcelDTO setCityName(String cityName) {
        this.cityName = cityName;
        return this;
    }
}