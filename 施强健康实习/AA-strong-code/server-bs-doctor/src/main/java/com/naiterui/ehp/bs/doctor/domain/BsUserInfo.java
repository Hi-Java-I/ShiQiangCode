package com.naiterui.ehp.bs.doctor.domain;

import lombok.*;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

/**
 * 健康管家用户信息表(医药代表-基础信息)
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "bs_user_info")
public class BsUserInfo implements Serializable {
	
	private static final long serialVersionUID = -241293351537863475L;

	@Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    private Long id;
	
	/**
	 * 姓名
	 */
	@Column(name = "user_name")
	private String userName;
	/**
	 * 联系电话
	 */
	@Column(name = "phone")
    private String phone;
	/**
     * erpID
     */
	@Column(name = "erp_id")
    private String erpId;
	/**
     * 部门ID
     */
	@Column(name = "department_id")
    private Long departmentId;
    /**
     * 职位ID
     */
	@Column(name = "title_id")
    private Long titleId;
    /**
     * 账户状态0:正常，1:离职
     */
	@Column(name = "account_status", length = 1)
    private Integer accountStatus;

	/**
	 * 用户中心的用户id
	 */
	@Column(name = "uc_user_id")
	private Long ucUserId = 0L;
	/**
     * 离职时间
     */
	@Column(name = "resignation_time")
    private Date resignationTime;
	
	@Column(name = "created_at")
    private Date createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "changed_by")
    private String changedBy;

    @Column(name = "changed_at")
    private Date changedAt;



}
