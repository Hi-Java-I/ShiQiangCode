package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 老的 b2c 服务中,订单的状态信息
 *
 * @author liuqiuyi
 * @date 2022/8/9 17:26
 */
@AllArgsConstructor
@Getter
public enum B2cOrderStatusEnum {
	/**
	 * 待付款
	 */
	PENDING(1, "待付款"),
	/**
	 * 待审核
	 */
	WAIT_AUDIT(2, "待审核"),
	/**
	 * 订单审核完成
	 */
	AUDIT_COMPLETE(3, "订单审核完成"),
	/**
	 * 库房分配完成
	 */
	ASSIGNED_COMPLETE(4, "库房分配完成"),
	/**
	 * 药店已确认订单
	 */
	WAREHOUSE_CONFIRM(5, "药店已确认订单"),
	/**
	 * 订单已发货
	 */
	SHIPPING(6, "订单已发货"),
	/**
	 * 订单已签收
	 */
	RECEIVED(7, "订单已签收"),

	/**
	 * 已取消
	 */
	CANCELLED(8, "已取消"),

	;

	/**
	 * 业务订单状态
	 */
	private Integer status;
	/**
	 * 业务订单状态描述
	 */
	private String statusDescribe;

	/**
	 * 根据订单状态值获取订单状态枚举
	 */
	public static B2cOrderStatusEnum getEnumByStatus(Integer status) {
		B2cOrderStatusEnum[] enums = B2cOrderStatusEnum.values();
		for (B2cOrderStatusEnum e : enums) {
			if (e.getStatus().equals(status)) {
				return e;
			}
		}
		return null;
	}
}
