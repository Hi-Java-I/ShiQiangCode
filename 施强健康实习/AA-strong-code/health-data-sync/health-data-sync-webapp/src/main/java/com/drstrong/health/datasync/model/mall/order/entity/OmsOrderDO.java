package com.drstrong.health.datasync.model.mall.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
 * <p>
 * 订单主表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("oms_order")
public class OmsOrderDO implements Serializable {

	private static final long serialVersionUID = 1L;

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
	 * 老的 e_order 表 id
	 */
	@Builder.Default
	@TableField(value = "e_order_id")
	private Long eOrderId = 0L;

	/**
	 * 父订单编号，如果是父订单，则此值为0
	 */
	@Builder.Default
	private String parentOrderSn = "0";

	/**
	 * 下单用户id
	 */
	private Long userId;

	/**
	 * 店铺id,如果是父订单，则此值为0
	 */
	@Builder.Default
	private Long storeId = 0L;
	/**
	 * 供应商id
	 */
	@Builder.Default
	private Long supplierId = 0L;

	private Integer orderStatus;

	private Integer orderSubStatus;

	private Integer payType;

	private Integer payStatus;
	/**
	 * 支付流水号
	 */
	@Builder.Default
	private String payTransactionId = "";
	/**
	 * 收款渠道
	 */
	@Builder.Default
	private Integer payChannel = 1;

	/**
	 * 配送方式：1物流配送；
	 */
	@Builder.Default
	private Integer deliveryType = 1;

	/**
	 * 订单类型：0：未知类型；1：仅普通商品；2：包含健康辅助方的订单；3：问诊订单；4.西药订单；5：中药订单。默认为0，未知类型
	 */
	private Integer orderType;

	@Builder.Default
	private Integer sourceType = 1;

	/**
	 * 是否有积分或者优惠券抵扣?1：是，0：否。
	 */
	@Builder.Default
	private Boolean hasDiscount = Boolean.FALSE;
	/**
	 * 实际支付金额(分)
	 */
	private Integer payTotalAmount;
	/**
	 * 运费金额(分)
	 */
	private Integer deliveryAmount;
	/**
	 * 订单总金额(分)
	 */
	private Integer productTotalAmount;

	/**
	 * 是否需要发票(0:不需要，1：需要，默认不需要，用户点击后开启)
	 */
	private Boolean needInvoice;

	/**
	 * 订单备注
	 */
	private String remark;

	/**
	 * 支付时间
	 */
	private LocalDateTime paymentTime;

	/**
	 * 发货时间
	 */
	private LocalDateTime deliveryTime;

	/**
	 * 确认收货时间
	 */
	private LocalDateTime receiverTime;

	/**
	 * 订单完成时间
	 */
	private LocalDateTime completedTime;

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
	 * 患者删除标识：0：正常 1：删除
	 */
	private Boolean patientDelFlag;

	private String reviewContent;
}
