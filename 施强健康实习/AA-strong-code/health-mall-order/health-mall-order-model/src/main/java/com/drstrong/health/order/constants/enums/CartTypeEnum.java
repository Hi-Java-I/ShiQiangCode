package com.drstrong.health.order.constants.enums;

/**
 * 购物车类型枚举
 *
 * @author zkp
 * @date 2021/12/21 21:10
 */
public enum CartTypeEnum {
	/**
	 *
	 */
	B2C(1, "B2C 购物车"),
	MALL(2, "商城购物车"),
	;

	private Integer code;

	private String value;

	CartTypeEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
