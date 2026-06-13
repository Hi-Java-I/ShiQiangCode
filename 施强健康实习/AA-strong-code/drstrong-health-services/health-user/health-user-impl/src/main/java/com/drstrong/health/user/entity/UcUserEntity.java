package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author Mars
 * @description 用户信息表
 * @date 2021-08-26 20:02:52
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("uc_user")
public class UcUserEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId(type = IdType.INPUT)
	private Long id;
	/**
	 * 用户名
	 */
	private String nickname;
	/**
	 * 用户真实姓名
	 */
	private String realName;
	/**
	 * 年龄
	 */
	private Integer age;
	/**
	 * 身份证
	 */
	private String idCard;
	/**
	 * 性别 0：男性 1：女性 2：未知
	 */
	private Integer gender;
	/**
	 * 邮箱
	 */
	private String email;
	/**
	 * 手机号
	 */
	private String mobile;
	/**
	 * 微信唯一标识
	 */
	private String unionId;
	/**
	 * 苹果唯一标识
	 */
	private String appleId;
	/**
	 * 密码
	 */
	private String pwd;
	/**
	 * 盐
	 */
	private String salt;
	/**
	 * 头像地址
	 */
	private String headUrl;

	/**
	 * 状态  0：禁用   1：正常
	 */
	private Integer accountStatus;
	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	private Date createdAt;
	/**
	 * 创建人
	 */
	private Integer createdBy;
	/**
	 * 修改时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date changedAt;
	/**
	 * 修改人
	 */
	private Integer changedBy;
	/**
	 * 是否删除 0：正常 1：删除
	 */
	@TableLogic
	private Integer delFlag;

	@TableField(exist = false)
	private List<UcRoleEntity> ucRoleList;

	/**
	 * 是否产生新的角色
	 * 如当前用户是医生账号，但是他注册了患者账号也应该是一个新角色，也是注册的用户
	 */
	@TableField(exist = false)
	private boolean isNewRoleUser = false;

	/**
	 * erpId
	 */
	private String erpId;

	@TableField(exist = false)
	private Long companyId;

	/**
	 * 手机密文
	 */
	@EncryptField(coveredBy = "mobile")
	private String encryptMobile;
	/**
	 * 身份证密文
	 */
	@EncryptField(coveredBy = "idCard")
	private String encryptIdCard;

	@TableField(exist = false)
	private String username;

	@TableField(exist = false)
	private String password;
}
