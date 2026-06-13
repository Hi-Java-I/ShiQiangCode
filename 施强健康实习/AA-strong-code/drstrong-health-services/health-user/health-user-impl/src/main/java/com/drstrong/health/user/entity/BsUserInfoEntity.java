package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:07:45
 */
@Data
@TableName("bs_user_info")
public class BsUserInfoEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId(value = "id", type = IdType.AUTO)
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
	 * ERP Id
	 */
	private String erpId;
	/**
	 * 大区id
	 */
	private Long departmentId;

	private Long companyId;
	/**
	 * 职位Id
	 */
	private Long titleId;
	/**
	 * 账户状态0:正常，1:离职
	 */
	private Integer accountStatus;
    /**
     * 离职时间
     */
    private LocalDateTime resignationTime;
	/**
	 * 注册时间
	 */
	@TableField(fill = FieldFill.INSERT)
	private Date createdAt;
	/**
	 * 创建人
	 */
	private String createdBy;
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
	 * 用户中心的userId
	 */
	private Long ucUserId;

    /**
     * 标记是否注册环信
     */
    private Boolean flag;

}
