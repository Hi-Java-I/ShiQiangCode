package com.drstrong.health.third.party.model.his.enums;

import java.util.Objects;

/**
 * HIS 的交易状态枚举
 *
 * @author liuqiuyi
 * @date 2023/2/13 14:35
 */
public enum TradeStatusEnum {
	/**
	 *
	 */
	SUCCESS("succ", "成功"),
	EXP("exp", "异常，待核验"),
	FAIL("fail", "明确失败"),
	CLOSED("closed", "关闭"),
	;

	private String name;

	private String value;

	public static String getValueByName(String name) {
		for (TradeStatusEnum tradeStatusEnum : TradeStatusEnum.values()) {
			if (Objects.equals(tradeStatusEnum.getName(), name)) {
				return tradeStatusEnum.getValue();
			}
		}
		return null;
	}

	TradeStatusEnum(String name, String value) {
		this.name = name;
		this.value = value;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
