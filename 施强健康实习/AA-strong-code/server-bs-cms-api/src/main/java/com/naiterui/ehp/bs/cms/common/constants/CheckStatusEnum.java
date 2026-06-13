package com.naiterui.ehp.bs.cms.common.constants;

import lombok.Getter;

import java.util.Objects;

/**
 * 审核状态(0:待审核,1:通过,2:不通过)
 *
 * @author lsx
 * @date 2021/12/9 15:36
 */
@Getter
public enum CheckStatusEnum {
	/**
	 *
	 */
	CHECK_STATUS_WAIT(0, "待审核"),
	CHECK_STATUS_PASS(1, "通过"),
	CHECK_STATUS_REJECT(2, "不通过"),
	;

	private final Integer code;

	private final String value;

	CheckStatusEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public static String getNameByCode(Integer code) {
		if (Objects.isNull(code)) {
			return "";
		}
		for (CheckStatusEnum value : CheckStatusEnum.values()) {
			if (Objects.equals(value.getCode(), code)) {
				return value.getValue();
			}
		}
		return "";
	}

}
