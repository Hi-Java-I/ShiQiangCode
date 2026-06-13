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
public enum OperationPrescriptionTypeEnum {

	RECOMMEND(1, "推荐处方"),
	PRESCRIPTION(2, "协定方"),
	COMBINATION_PRESCRIPTION(3, "推荐方(组合方)")
	;

	private final Integer code;

	private final String value;

	OperationPrescriptionTypeEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public static String getNameByCode(Integer code) {
		if (Objects.isNull(code)) {
			return "";
		}
		for (OperationPrescriptionTypeEnum value : OperationPrescriptionTypeEnum.values()) {
			if (Objects.equals(value.getCode(), code)) {
				return value.getValue();
			}
		}
		return "";
	}

	public static boolean isRecommend(Integer code){
		return RECOMMEND.getCode().equals(code);
	}

}
