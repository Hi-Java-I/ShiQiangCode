package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * 操作人类型枚举
 *
 * @author liuqiuyi
 * @date 2022/9/22 17:12
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum OperateTypeEnum {
    /**
     *
     */
    PATIENT(1, "患者"),
    DOCTOR(2, "医生"),
    SALES_PERSON(3, "销售"),
    DOCTOR_ASSISTANT(4, "医生助手"),
    CMS(8, "CMS用户"),
    SYSTEM(9, "系统"),
    DOCTOR_HELPER(10, "医生学生账号"),
    TREASURER(11, "财务人员账号");

	private Integer code;

	private String value;

	public static String getValueByCode(Integer code) {
		return Arrays.stream(OperateTypeEnum.values())
				.filter(operateTypeEnum -> Objects.equals(operateTypeEnum.getCode(), code))
				.findFirst()
				.map(OperateTypeEnum::getValue)
				.orElse(null);
	}
}
