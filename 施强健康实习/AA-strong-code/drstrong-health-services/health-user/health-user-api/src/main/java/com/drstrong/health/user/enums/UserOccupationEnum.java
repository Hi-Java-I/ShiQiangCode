package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 用户职业枚举
 *
 * @author liuqiuyi
 * @date 2022/9/17 11:28
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum UserOccupationEnum {

	DOCTOR("doctor", "医生"),
	DIETITIAN("dietitian", "营养师"),
	PSYCHOLOGICAL_COUNSELOR("psychological_counselor", "心理咨询师"),
	PUBLIC_HEALTH_SPECIALIST("public_health_specialist", "公共卫生师"),
	DISEASE_CENTER_RESEARCHER("disease_center_researcher", "疾控中心研究员"),
	NURSE("nurse", "护士"),
	;

	private String code;

	private String value;

	public static String getValueByCode(String code) {
		for (UserOccupationEnum contractStatusEnum : UserOccupationEnum.values()) {
			if (Objects.equals(code, contractStatusEnum.getCode())) {
				return contractStatusEnum.getValue();
			}
		}
		return null;
	}

}
