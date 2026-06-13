package com.naiterui.ehp.bs.doctor.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum UserTypeEnum {

	PATIENT(1, "患者"),
	DOCTOR(2, "医生"),
	ASSISTANT(3, "销售"),
	DOCTOR_ASSISTANT(4, "医助"),
	;

	private Integer code;

	private String value;

	public static String getValueByCode(Integer code) {
		return Arrays.stream(UserTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
				.map(UserTypeEnum::getValue).orElse(CharSequenceUtil.EMPTY);
	}
}
