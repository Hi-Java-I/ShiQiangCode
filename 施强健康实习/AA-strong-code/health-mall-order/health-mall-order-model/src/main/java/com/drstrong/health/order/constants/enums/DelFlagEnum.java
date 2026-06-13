package com.drstrong.health.order.constants.enums;

import lombok.Getter;

/**
 * 删除状态的枚举
 *
 * @author liuqiuyi
 * @date 2021/12/9 15:36
 */
@Getter
public enum DelFlagEnum {
	/**
	 *
	 */
	IS_DELETED(1, "已删除"),
	UN_DELETED(0, "未删除"),
	;

	private final Integer code;

	private final String value;

	DelFlagEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

}
