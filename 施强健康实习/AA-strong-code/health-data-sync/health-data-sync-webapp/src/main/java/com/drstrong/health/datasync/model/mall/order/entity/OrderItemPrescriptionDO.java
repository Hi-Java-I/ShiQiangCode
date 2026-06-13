package com.drstrong.health.datasync.model.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @ClassName: OrderItemPrescription
 * @Author:fant
 * @Description: 订单明细
 * @Date:Create in 15:24 2022/8/5
 * @version: v2.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("oms_order_item_prescription")
public class OrderItemPrescriptionDO implements Serializable {
	private static final long serialVersionUID = -2531393693948667739L;
	/**
	 * 自增主键
	 */
	@TableId(value = "id", type = IdType.INPUT)
	private Long id;

	/**
	 * 订单编号
	 */
	private String orderSn;
	/**
	 * sku编码
	 */
	private String skuCode;
	/**
	 * sku类型：0商品，1药品，2中药
	 */
	private Integer productType;
	/**
	 * 当前处方购买的数量
	 */
	private Integer quantity;
	/**
	 * 处方类型，处方类型，1-西药 2-中药 3-健康辅助方
	 */
	private Integer businessType;
	/**
	 * 中药处方/西药处方/健康辅助方id
	 */
	private Long businessId;
	/**
	 * 中药处方/西药处方/健康辅助方编号
	 */
	private String businessSn;

	/**
	 * 创建(提交)时间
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
	 * 是否删除：0：正常 1：删除
	 */
	private Boolean delFlag;

	/**
	 * 版本号，用来做乐观锁控制
	 */
	private Integer version;
}
