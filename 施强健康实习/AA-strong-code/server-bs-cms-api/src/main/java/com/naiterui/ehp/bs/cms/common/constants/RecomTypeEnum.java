package com.naiterui.ehp.bs.cms.common.constants;

import lombok.Getter;

import java.util.Objects;

/**
 * 处方类型的枚举
 *
 * @author lsx
 * @date 2021/12/9 15:36
 */
@Getter
public enum RecomTypeEnum {
	/**
	 *
	 */
	RECOM_TYPE_WS(1, "西药处方"),
	RECOM_TYPE_CH(2, "中药处方"),
	;

	private final Integer code;

	private final String value;

	RecomTypeEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public static String getNameByCode(Integer code) {
		if (Objects.isNull(code)) {
			return "";
		}
		for (RecomTypeEnum value : RecomTypeEnum.values()) {
			if (Objects.equals(value.getCode(), code)) {
				return value.getValue();
			}
		}
		return "";
	}

}
