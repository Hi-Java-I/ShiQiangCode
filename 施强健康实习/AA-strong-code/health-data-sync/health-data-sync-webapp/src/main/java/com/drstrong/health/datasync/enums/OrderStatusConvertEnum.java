package com.drstrong.health.datasync.enums;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.LogisticsOrderMapper;
import com.drstrong.health.datasync.model.ehp.entity.LogisticsOrder;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 订单状态转换枚举
 *
 * @author liuqiuyi
 * @date 2022/11/29 13:58
 */
public enum OrderStatusConvertEnum {
	/**
	 * 待付款
	 */
	PENDING(1, 1, 11),
	/**
	 * 待审核
	 */
	WAIT_AUDIT(2, 2, 21),
	/**
	 * 订单审核完成
	 */
	AUDIT_COMPLETE(3, 2, 22),
	/**
	 * 库房分配完成
	 */
	ASSIGNED_COMPLETE(4, 2, 22),
	/**
	 * 药店已确认订单
	 */
	WAREHOUSE_CONFIRM(5, 2, 25),
	/**
	 * 订单已发货
	 */
	SHIPPING(6, 3, null),
	/**
	 * 订单已签收
	 */
	RECEIVED(7, 4, 41),
	/**
	 * 已取消
	 */
	CANCELLED(8, 5, null),
	;

	private Integer oldOrderStatus;

	private Integer newOrderStatus;

	private Integer newOrderSubStatus;

	private static final Map<String, Integer> CONTENT_ORDER_SUB_STATUS_MAP = new HashMap<>();

	private static LogisticsOrderMapper logisticsOrderMapper;

	/**
	 * 根据老订单的订单 status 获取新的订单状态(子状态)
	 *
	 * @author liuqiuyi
	 * @date 2022/11/29 14:49
	 */
	public static Integer getNewOrderSubStatusByOldStatus(Integer oldOrderStatus, String content, String orderSn, Long eOrderId, LocalDateTime payTime) {
		if (Objects.isNull(oldOrderStatus)) {
			return -1;
		}
		for (OrderStatusConvertEnum orderStatusConvertEnum : OrderStatusConvertEnum.values()) {
			if (Objects.equals(orderStatusConvertEnum.getOldOrderStatus(), oldOrderStatus) && Objects.nonNull(orderStatusConvertEnum.getNewOrderSubStatus())) {
				return orderStatusConvertEnum.getNewOrderSubStatus();
			}
		}
		// 判断 content 是否在固定值中
		if (Objects.equals(oldOrderStatus, CANCELLED.oldOrderStatus) && CONTENT_ORDER_SUB_STATUS_MAP.containsKey(content)) {
			// 如果是 处方作废取消订单，需要看有没有支付时间，有转成 52-已支付未下发店铺前取消，没有 53-未支付用户手动取消
			Integer status = CONTENT_ORDER_SUB_STATUS_MAP.get(content);
			if (ObjectUtil.equal(52, status) && ObjectUtil.isNull(payTime)) {
				return 53;
			} else {
				return status;
			}
		}
		// 其余的需要查询数据库才能确定状态
		if (Objects.equals(oldOrderStatus, SHIPPING.oldOrderStatus) && StrUtil.isNotBlank(orderSn)) {
			if (Objects.isNull(logisticsOrderMapper)) {
				logisticsOrderMapper = SpringUtil.getBean(LogisticsOrderMapper.class);
			}
			LambdaQueryWrapper<LogisticsOrder> queryWrapper = new LambdaQueryWrapper<LogisticsOrder>()
					.eq(LogisticsOrder::getOrderId, eOrderId).eq(LogisticsOrder::getDelFlag, 0)
					.last("limit 1");
			LogisticsOrder logisticsRouteOrderDO = logisticsOrderMapper.selectOne(queryWrapper);
			return Objects.nonNull(logisticsRouteOrderDO) && StrUtil.isNotEmpty(logisticsRouteOrderDO.getDeliveryId()) ? 31 : 32;
		}
		return -1;
	}

	/**
	 * 根据老订单的订单 status 获取新的订单状态(父状态)
	 *
	 * @author liuqiuyi
	 * @date 2022/11/29 14:07
	 */
	public static Integer getNewOrderStatusByOldStatus(Integer oldOrderStatus) {
		if (Objects.isNull(oldOrderStatus)) {
			return 0;
		}
		for (OrderStatusConvertEnum orderStatusConvertEnum : OrderStatusConvertEnum.values()) {
			if (Objects.equals(orderStatusConvertEnum.getOldOrderStatus(), oldOrderStatus)) {
				return orderStatusConvertEnum.getNewOrderStatus();
			}
		}
		return 0;
	}

	static {
		CONTENT_ORDER_SUB_STATUS_MAP.put("订单超时未支付，系统主动取消订单", 51);
		CONTENT_ORDER_SUB_STATUS_MAP.put("用户取消订单", 53);
		CONTENT_ORDER_SUB_STATUS_MAP.put("CMS主动取消订单", 54);
		CONTENT_ORDER_SUB_STATUS_MAP.put("英特取消订单", 55);
		CONTENT_ORDER_SUB_STATUS_MAP.put("DS发货系统主动取消订单", 55);
		CONTENT_ORDER_SUB_STATUS_MAP.put("处方作废取消订单", 52);
	}

	OrderStatusConvertEnum(Integer oldOrderStatus, Integer newOrderStatus, Integer newOrderSubStatus) {
		this.oldOrderStatus = oldOrderStatus;
		this.newOrderStatus = newOrderStatus;
		this.newOrderSubStatus = newOrderSubStatus;
	}

	public Integer getOldOrderStatus() {
		return oldOrderStatus;
	}

	public void setOldOrderStatus(Integer oldOrderStatus) {
		this.oldOrderStatus = oldOrderStatus;
	}

	public Integer getNewOrderStatus() {
		return newOrderStatus;
	}

	public void setNewOrderStatus(Integer newOrderStatus) {
		this.newOrderStatus = newOrderStatus;
	}

	public Integer getNewOrderSubStatus() {
		return newOrderSubStatus;
	}

	public void setNewOrderSubStatus(Integer newOrderSubStatus) {
		this.newOrderSubStatus = newOrderSubStatus;
	}
}
