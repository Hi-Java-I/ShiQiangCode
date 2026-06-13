package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * <pre>
 *    订单组织架构表
 * </pre>
 * bs_order_dept
 *
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("bs_order_dept")
public class OrderDeptDO implements java.io.Serializable {


	private static final long serialVersionUID = 6514609862376473648L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 订单号
	 */
	private String orderSn;
	/**
	 * 订单id
	 */
	private Long orderId;

	/**
	 * 医药代表ID
	 */
	private Long businessId;

	/**
	 * 代表名称
	 */
	private String businessName;

	/**
	 * 部门ID
	 */
	@TableField(value = "dept_id")
	private Long deptId;

	/**
	 * 医生名称
	 */
	private String deptName;
	/**
	 * 医生ID
	 */
	private Long doctorId;

	/**
	 * 医生名称
	 */
	private String doctorName;
	/**
	 * 部门领导ID
	 */
	private Long leaderId;

	/**
	 * 部门领导名称
	 */
	private String leaderName;

	/**
	 * 是否删除
	 */
	private Integer delFlag;

	/**
	 * 岗位类型
	 */
	private Integer jobType;

	/**
	 * 是否bd所属部门
	 */
	private Integer bdDepart;
	/**
	 * 架构层级
	 */
	private String content;

	/**
	 * 创建人
	 */
	private String createdBy;

	/**
	 * 创建时间
	 */
	private Date createdAt;

	/**
	 * 修改时间
	 */
	private Date changedAt;

	/**
	 * 修改人
	 */
	private String changedBy;

	/**
	 * 乐观锁
	 */
	private Integer version;
}
