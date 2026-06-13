package com.naiterui.ehp.bs.cms.modules.bankCard.enmus;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * 银行卡类型 枚举
 *
 * @author liuqiuyi
 * @date 2022/9/20 17:25
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum CardTypeEnum {
	/**
	 * 0 本人卡 1 亲属卡
	 */
	MY_CARD(0, "本人卡"),
	RELATIVITY_CARD(1, "亲属卡"),
	;

	private Integer code;

	private String value;

	public static String getValueByCode(Integer code) {
		return Arrays.stream(CardTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
				.map(CardTypeEnum::getValue).orElse(CharSequenceUtil.EMPTY);
	}
}
