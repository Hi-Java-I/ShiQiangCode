package com.drstrong.health.datasync.model.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("oms_order_operate_history")
public class OrderOperateHistoryDO {

	private static final long serialVersionUID = 1L;

	/**
	 * 自增主键
	 */
	@TableId(value = "id", type = IdType.INPUT)
	private Long id;

	/**
	 * 订单类型
	 */
	@Builder.Default
	private Integer orderType = 99;

	/**
	 * 订单编号
	 */
	private String orderSn;

	/**
	 * 操作人：0：用户；2：系统；3：后台管理员
	 */
	@Builder.Default
	private Integer operateType = 2;

	/**
	 * 操作人id，系统操作则为0
	 */
	private Long operateUserId;

	/**
	 * 操作内容
	 */
	@Builder.Default
	private String content = "";

	/**
	 * 操作之前订单主状态
	 */
	@Builder.Default
	private Integer beforeOrderStatus = 0;

	/**
	 * 操作之前订单子状态
	 */
	@Builder.Default
	private Integer beforeOrderSubStatus = 0;

	/**
	 * 操作之后订单主状态
	 */
	@Builder.Default
	private Integer afterOrderStatus = 0;

	/**
	 * 操作之后订单子状态
	 */
	@Builder.Default
	private Integer afterOrderSubStatus = 0;

	/**
	 * 备注
	 */
	@Builder.Default
	private String remark = "";

	/**
	 * 创建时间
	 */
	private LocalDateTime createdAt;

	/**
	 * 创建人
	 */
	private Long createdBy;

	/**
	 * 修改时间
	 */
	private LocalDateTime changedAt;

	/**
	 * 修改人
	 */
	private Long changedBy;

	/**
	 * 是否删除：0正常；1删除
	 */
	private Boolean delFlag;
}
