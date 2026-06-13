package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * 互联网医院 id 枚举 (仅 合同签署使用)
 *
 * @author liuqiuyi
 * @date 2022/9/16 19:13
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum AgencyIdEnum {
	/**
	 * 集团ID（-1：三方公司。0：浙江施强医疗科技有限公司，1：海南互联网医院，2：杭州桐庐施强互联网医院）
	 */
	TRIPARTITE_COMPANY(-1, "三方公司"),
	SQ(0, "施强数智健康产业集团有限公司"),
	HAI_NAN(1, "海南互联网医院"),
	TONG_LU(2, "桐庐施强互联网医院"),
	TONG_LU_NEW(3, "杭州桐庐施强医院有限公司"),
	;

	private Integer code;

	private String name;

	public static String getNameByCode(Integer code) {
		for (AgencyIdEnum agencyIdEnum : AgencyIdEnum.values()) {
			if (Objects.equals(agencyIdEnum.getCode(), code)) {
				return agencyIdEnum.getName();
			}
		}
		return null;
	}
}
