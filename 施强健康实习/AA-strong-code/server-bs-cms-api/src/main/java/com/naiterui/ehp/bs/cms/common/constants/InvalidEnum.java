package com.naiterui.ehp.bs.cms.common.constants;

import com.drstrong.health.common.enums.ActivityCyclePlanActionTypeEnum;
import com.drstrong.health.common.enums.PrescriptionSourceTypeEnum;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 *作废状态枚举
 *
 * @author lsx
 * @date 2021/12/9 15:36
 */
@Getter
public enum InvalidEnum {
	/**
	 *
	 */
	IS_DELETED(0, "正常"),
	UN_DELETED(1, "作废"),
	;

	private final Integer code;

	private final String value;

	InvalidEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public static String getNameByCode(Integer code) {
		if (Objects.isNull(code)) {
			return "";
		}
		for (InvalidEnum value : InvalidEnum.values()) {
			if (Objects.equals(value.getCode(), code)) {
				return value.getValue();
			}
		}
		return "";
	}
	public static InvalidEnum getByCode(Integer code) {
		return Arrays.stream(InvalidEnum.values()).filter(x -> Objects.equals(code, x.getCode()))
				.findFirst().orElse(null);
	}

}
