package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum AiSceneBusinessTypeEnum {

	PRESCRIPTION(1, "处方业务"),
	CURE_RESERVE(2,"预约单业务")
	;

	private Integer code;

	private String name;

	public static String getNameByCode(Integer code) {
		for (AiSceneBusinessTypeEnum agencyIdEnum : AiSceneBusinessTypeEnum.values()) {
			if (Objects.equals(agencyIdEnum.getCode(), code)) {
				return agencyIdEnum.getName();
			}
		}
		return null;
	}
}
