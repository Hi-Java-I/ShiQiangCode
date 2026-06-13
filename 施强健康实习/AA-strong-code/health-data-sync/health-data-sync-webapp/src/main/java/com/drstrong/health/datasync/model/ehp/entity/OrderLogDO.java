package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * <pre>
 *    订单流水表
 * </pre>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("e_order_log")
public class OrderLogDO implements java.io.Serializable {

	private static final long serialVersionUID = -8373440463019966445L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 订单ID
	 */
	private Long orderId;

	/**
	 * 操作内容
	 */
	private String content;

	/**
	 * 操作之前订单状态
	 */
	private Integer beforeOrderStatus;

	/**
	 * 操作之后订单状态
	 */
	private Integer afterOrderStatus;


	/**
	 * 创建时间
	 */
	private Date createdAt;

	/**
	 * 创建人
	 */
	private String createdBy;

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
