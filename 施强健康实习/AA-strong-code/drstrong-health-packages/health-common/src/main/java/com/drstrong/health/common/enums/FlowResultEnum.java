package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum FlowResultEnum {

	FLOW_RESULT_VERY_GOOD(1, "很好"),
	FLOW_RESULT_GOOD(2, "良好"),
	FLOW_RESULT_COMMONLY(3, "一般"),
	FLOW_RESULT_BAD(4, "不好"),
	FLOW_RESULT_NO_REPLY(5, "无回复");

	private Integer code;

	private String name;

	public static String getNameByCode(Integer code) {
		return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
				.map(FlowResultEnum::getName).orElse(CharSequenceUtil.EMPTY);
	}
}
