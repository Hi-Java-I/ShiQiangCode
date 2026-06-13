package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Mars
 * @description
 * @date 2021-08-31 21:12:32
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
//@TableName("uc_login_info")
@TableName("uc_login_info")
public class UcLoginInfoEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId
	private Long id;
	/**
	 * 用户ID
	 */
	private Long userId;
	/**
	 * 设备编号
	 */
	private String deviceSn;
	/**
	 * 账号类型 1 患者 2 医生
	 */
	private Integer accountType;
	/**
	 * 登录平台类型 1 APP 2 微信小程序 3 微信公众号(桐庐) 4 微信公众号(海南) 5 PC端 6 支付宝
	 */
	private Integer platformType;
	/**
	 * 登录方式 ：1 手机登录 2 微信登录 3 密码登录
	 */
	private Integer loginType;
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
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	private Date createdAt;
	/**
	 * 创建人
	 */
	private Long createdBy;
	/**
	 * 修改时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date changedAt;
	/**
	 * 修改人
	 */
	private Long changedBy;
	/**
	 * 是否删除 0：正常 1：删除
	 */
	@TableLogic
	private Integer delFlag;

}
