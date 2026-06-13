package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 医生业务归属表VO
 *
 * @Description 医生业务归属表信息，用于前端显示

 * @version 2015年10月21日15:26:11 by Gaoll
 */
@JsonIgnoreProperties(ignoreUnknown=true)
public class DoctorRelationLogVO implements Serializable {

	private static final long serialVersionUID = -7032456855344796543L;
	
	private String largeArea;//大区
	private String provinceArea;//省份
	private String cityArea;//城市
	private String manager;//管理者
	private String createdAt;//修改时间
	
	public String getLargeArea() {
		return largeArea;
	}
	public void setLargeArea(String largeArea) {
		this.largeArea = largeArea;
	}
	public String getProvinceArea() {
		return provinceArea;
	}
	public void setProvinceArea(String provinceArea) {
		this.provinceArea = provinceArea;
	}
	public String getCityArea() {
		return cityArea;
	}
	public void setCityArea(String cityArea) {
		this.cityArea = cityArea;
	}
	public String getManager() {
		return manager;
	}
	public void setManager(String manager) {
		this.manager = manager;
	}
	public String getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}
	
}
