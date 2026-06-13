package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ChatSummaryTypeEnum {

	GUIDE_RESULT_TYPE(1, "导诊结果"),
	PRESCRIPTION_WAIT_BUY(2, "处方待购"),
	AI_GUIDE_CONSULT(3, "AI引导问诊小结"),
	CHAT_FOLLOWUP_TASK(4,"复诊跟踪"),
	CHAT_FOLLOWUP_REMIND(5,"复诊提醒"),
	CHAT_PATIENT_PRIVATE(6,"患者私聊"),
	CHAT_FOLLOWUP_DATE_DISAGREE(7,"复诊日期不同意"),
	CHAT_SUPPLEMENT_MEDICAL(8,"填写诊断及复诊日期"),
	INTENTIONAL_MEDICATION(9,"填写意图用药")
	;

	private Integer code;

	private String name;

	public static String getNameByCode(Integer code) {
		for (ChatSummaryTypeEnum agencyIdEnum : ChatSummaryTypeEnum.values()) {
			if (Objects.equals(agencyIdEnum.getCode(), code)) {
				return agencyIdEnum.getName();
			}
		}
		return null;
	}
}
