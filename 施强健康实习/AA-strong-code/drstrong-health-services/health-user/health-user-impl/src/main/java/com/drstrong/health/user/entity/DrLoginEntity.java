package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:11:14
 */
@Data
@TableName("dr_login")
public class DrLoginEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId
	private Long id;
	/**
	 * 电话
	 */
	private String phoneNum;
	/**
	 * 密码
	 */
	private String password;
	/**
	 * 推荐人的推荐码(上级)
	 */
	private String inviterCode;
	/**
	 * 推广类型0:商务代表，1:医生,2:其他(主动注册)
	 */
	private Integer type;
	/**
	 * 关联Id(上级)，即邀请码对应的商务代表或者医生的id
	 */
	private Long relationId;
	/**
	 * 密码盐
	 */
	private String salt;
	/**
	 * 推荐码（本人）
	 */
	private String recommCode;
	/**
	 * 最后一次登陆时间
	 */
	private Date lastLoginTime;
	/**
	 * 医生已登陆token
	 */
	private String token;
	/**
	 * 设备编号
	 */
	private String deviceSn;
	/**
	 * 机型
	 */
	private String model;
	/**
	 * 登录IP
	 */
	private String ip;
	/**
	 * 登录地
	 */
	private String loginAddr;
	/**
	 * 最近改密时间
	 */
	private Date lastPwdModify;
	/**
	 * 创建人
	 */
	private String createdBy;
	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	private Date createdAt;
	/**
	 * 修改人
	 */
	private String changedBy;
	/**
	 * 修改时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date changedAt;
	/**
	 * 页面注册类型(推广),0:app，1:微信，2:dayone小程序,3:H5注册页
	 */
	private Integer regType;
	/**
	 * 用户中心的userId
	 */
	private Long ucUserId;

//	@TableField(exist = false)
//	private DoctorEntity doctorEntity;

	/**
	 * 手机号（加密）
	 */
	@EncryptField(coveredBy = "phoneNum")
	private String encryptMobile;
}
