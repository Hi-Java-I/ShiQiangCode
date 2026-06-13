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
public enum cardTypeEnum {
	/**
	 * 0 本人卡 1 亲属卡
	 */
	MY_CARD(0, "本人卡"),
	RELATIVITY_CARD(1, "亲属卡"),
	;

	private Integer code;

	private String value;

	public static String getValueByCode(Integer code) {
		return Arrays.stream(cardTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
				.map(cardTypeEnum::getValue).orElse(CharSequenceUtil.EMPTY);
	}

	public static boolean isMyCard(Integer code) {
		return Objects.equals(MY_CARD.code, code);
	}

	public static boolean isRelativityCard(Integer code) {
		return Objects.equals(RELATIVITY_CARD.code, code);
	}
}
