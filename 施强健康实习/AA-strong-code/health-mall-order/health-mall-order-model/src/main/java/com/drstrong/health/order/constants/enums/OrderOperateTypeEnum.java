package com.drstrong.health.order.constants.enums;

import lombok.Getter;

/**
 * 订单操作类型枚举
 *
 * @author liuqiuyi
 * @date 2022/1/4 16:50
 */
@Getter
public enum OrderOperateTypeEnum {
	/**
	 *
	 */
	USER(0, "用户"),
	SYSTEM(2, "系统"),
	ADMIN(3, "后台管理员"),
	;

	private final Integer code;
	private final String value;

	OrderOperateTypeEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

}
