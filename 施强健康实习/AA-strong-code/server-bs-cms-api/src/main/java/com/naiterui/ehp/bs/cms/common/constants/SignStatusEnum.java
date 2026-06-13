package com.naiterui.ehp.bs.cms.common.constants;

import lombok.Getter;

import java.util.Objects;

/**
 * 签名状态的枚举  签名状态，0:正常、1:异常、2:补签"
 *
 * @author lsx
 * @date 2021/12/9 15:36
 */
@Getter
public enum SignStatusEnum {
	/**
	 *
	 */
	SIGN_STATUS_NORMAL(0, "正常"),
	SIGN_STATUS_ERROR(1, "异常"),
	SIGN_STATUS_AGAIN(2, "补签"),
	;

	private final Integer code;

	private final String value;

	SignStatusEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public static String getNameByCode(Integer code) {
		if (Objects.isNull(code)) {
			return "";
		}
		for (SignStatusEnum value : SignStatusEnum.values()) {
			if (Objects.equals(value.getCode(), code)) {
				return value.getValue();
			}
		}
		return "";
	}

}
