/**
 * 
 */
package com.naiterui.ehp.bs.recommend.vo.require;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 求药列表
 * 
 * @author guoyongxiang
 * @since 2.3.0
 */
public class RequireVO implements Serializable {

	/**
	 * 字段或域定义：<code>serialVersionUID</code>
	 */
	private static final long serialVersionUID = -6149055609088699863L;
	/*
	 * 求药ID
	 */
	private Long requireId;
	/*
	 * 医生ID
	 */
	private Long doctorId;
	/*
	 * 医生姓名
	 */
	private String doctorName;
	/*
	 * 求药状态
	 */
	private Integer status;
	/*
	 * 创建时间
	 */
	private Date createdAt;
	/*
	 * 能否发起求药标识(0:不可以，1：可以)
	 */
	private Integer requireApplyStatus;
	/*
	 * 医生推荐单ID
	 */
	private Long recommendId;
	/*
	 * 求药明细
	 */
	private List<RequireDetailVO> items;

	/**
	 * 构造函数
	 */
	public RequireVO() {
		super();
	}

	/**
	 * 构造函数
	 * 
	 * @param requireId
	 * @param doctorId
	 * @param doctorName
	 * @param status
	 * @param createdAt
	 * @param items
	 */
	public RequireVO(Long requireId, Long doctorId, String doctorName, Integer status, Date createdAt,
			Integer requireApplyStatus,Long recommendId,List<RequireDetailVO> items) {
		super();
		this.requireId = requireId;
		this.doctorId = doctorId;
		this.doctorName = doctorName;
		this.status = status;
		this.createdAt = createdAt;
		this.requireApplyStatus = requireApplyStatus;
		this.recommendId = recommendId;
		this.items = items;
	}

	/**
	 * @return Long 取得域 requireId 的方法。
	 */
	public Long getRequireId() {
		return requireId;
	}

	/**
	 * @param requireId
	 *            对域 requireId 的设置方法.
	 */
	public void setRequireId(Long requireId) {
		this.requireId = requireId;
	}

	/**
	 * @return Long 取得域 doctorId 的方法。
	 */
	public Long getDoctorId() {
		return doctorId;
	}

	/**
	 * @param doctorId
	 *            对域 doctorId 的设置方法.
	 */
	public void setDoctorId(Long doctorId) {
		this.doctorId = doctorId;
	}

	/**
	 * @return String 取得域 doctorName 的方法。
	 */
	public String getDoctorName() {
		return doctorName;
	}

	/**
	 * @param doctorName
	 *            对域 doctorName 的设置方法.
	 */
	public void setDoctorName(String doctorName) {
		this.doctorName = doctorName;
	}

	/**
	 * @return Integer 取得域 status 的方法。
	 */
	public Integer getStatus() {
		return status;
	}

	/**
	 * @param status
	 *            对域 status 的设置方法.
	 */
	public void setStatus(Integer status) {
		this.status = status;
	}

	/**
	 * @return Date 取得域 createdAt 的方法。
	 */
	public Date getCreatedAt() {
		return createdAt;
	}

	/**
	 * @param createdAt
	 *            对域 createdAt 的设置方法.
	 */
	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	/**
	 * @return List<RequireDetailVO> 取得域 items 的方法。
	 */
	public List<RequireDetailVO> getItems() {
		return items;
	}

	/**
	 * @param items
	 *            对域 items 的设置方法.
	 */
	public void setItems(List<RequireDetailVO> items) {
		this.items = items;
	}

	public Integer getRequireApplyStatus() {
		return requireApplyStatus;
	}

	public void setRequireApplyStatus(Integer requireApplyStatus) {
		this.requireApplyStatus = requireApplyStatus;
	}

	public Long getRecommendId() {
		return recommendId;
	}

	public void setRecommendId(Long recommendId) {
		this.recommendId = recommendId;
	}
	
}
