package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@AllArgsConstructor
@Getter
public enum CommonConsultStatusEnum {
	TO_BE_CONSULTED(0, "待支付"),
	CONSULTING(1, "问诊中"),
	FINISHED(2, "超时自动结束"),
	AUTO_CANCELED(3, "超时自动取消"),
	DOCTOR_CANCELED(4, "医生主动取消"),
	TO_BE_ACCEPTED(5, "超时自动结束"),
	DOCTOR_FINISHED(21, "医生主动结束"),
	DOCTOR_REJECT_FINISHED(22, "医生拒诊"),
	DOCTOR_ACCEPT_TIMEOUT_FINISHED(23, "医生超时未接诊"),
	PATIENT_FINISHED(24, "患者取消"),
	;

	private final Integer value;

	private final String desc;

	public static CommonConsultStatusEnum getByValue(Integer value) {
		return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
	}

}
