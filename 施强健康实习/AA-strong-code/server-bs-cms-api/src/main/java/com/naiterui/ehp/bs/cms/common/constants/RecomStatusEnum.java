package com.naiterui.ehp.bs.cms.common.constants;

import lombok.Getter;

import java.util.Objects;

/**
 * 处方状态的枚举 0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消
 *
 * @author lsx
 * @date 2021/12/9 15:36
 */
@Getter
public enum RecomStatusEnum {
	/**
	 *
	 */
	RECOM_STATUS_NOPAY(0, "未购"),
	RECOM_STATUS_ALLPAY(1, "已全部购买"),
	RECOM_STATUS_HASORDER(2, "已下单"),
	RECOM_STATUS_PARTPAY(3, "部分购买"),
	RECOM_STATUS_HASCANCLE(4, "已取消"),
	;

	private final Integer code;

	private final String value;

	RecomStatusEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public static String getNameByCode(Integer code) {
		if (Objects.isNull(code)) {
			return "";
		}
		for (RecomStatusEnum value : RecomStatusEnum.values()) {
			if (Objects.equals(value.getCode(), code)) {
				return value.getValue();
			}
		}
		return "";
	}

}
