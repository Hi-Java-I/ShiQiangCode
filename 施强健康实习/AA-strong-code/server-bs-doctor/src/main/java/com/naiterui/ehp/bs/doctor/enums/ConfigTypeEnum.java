package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;


/**
 * @author lishixuan
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ConfigTypeEnum {

	/**
	 * 合作模式 0-医院合作 1-科室合作 2-个人合作
	 */
	TYPE_HOSPITAL(0, "医院合作"),
	TYPE_DEPARTMENT(1, "科室合作"),
	TYPE_DOCTOR(2, "个人合作"),
	;

	private Integer code;

	private String value;

	public static ConfigTypeEnum getByCode(Integer code) {
		return Arrays.stream(ConfigTypeEnum.values()).filter(configTypeEnum -> Objects.equals(configTypeEnum.getCode(), code))
				.findFirst().orElse(null);
	}
}
