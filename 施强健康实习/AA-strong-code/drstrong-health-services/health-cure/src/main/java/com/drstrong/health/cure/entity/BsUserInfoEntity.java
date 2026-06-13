package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 健康管家用户信息表
 */
@Data
@TableName("bs_user_info")
public class BsUserInfoEntity implements Serializable {
	
	private static final long serialVersionUID = -241293351537863475L;

	@TableId
    private Long id;
	
	/**
	 * 姓名
	 */
	private String userName;


	/**
	 * 联系电话
	 */
    private String phone;
	/**
     * erpID
     */
    private String erpId;
	/**
     * 部门ID
     */
    private Long departmentId;
    /**
     * 职位ID
     */
    private Long titleId;
    /**
     * 账户状态0:正常，1:离职
     */
    private Integer accountStatus;

	/**
	 * 用户中心的用户id
	 */
	private Long ucUserId;
	/**
     * 离职时间
     */
    private Date resignationTime;
	
    private Date createdAt;

    private String createdBy;

    private String changedBy;

    private Date changedAt;



}
