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

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("oms_order_receiver")
public class OrderReceiverDO implements Serializable {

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
	 * 0:购物订单，1:退货订单
	 */
	private Integer orderType;

	/**
	 * b2c的地址id
	 */
	private Long shippingInfoId;

	/**
	 * 收货人姓名
	 */
	private String receiverName;

	/**
	 * 收货人电话
	 */
	private String phone;

	/**
	 * 收货人邮编
	 */
	private String postCode;

	/**
	 * 省份/直辖市
	 */
	private String province;

	/**
	 * 前端回写需要的cityId
	 */
	private Long cityId;

	/**
	 * 城市
	 */
	private String city;

	/**
	 * 区县
	 */
	private String county;

	/**
	 * 详细地址
	 */
	private String detailAddress;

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
	 * 是否删除：0：正常 1：删除
	 */
	private Boolean delFlag;
}
