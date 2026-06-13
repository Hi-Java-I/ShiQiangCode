package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 合同状态枚举
 *
 * @author liuqiuyi
 * @date 2022/9/17 11:28
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ContractStatusEnum {
	/**
	 * 0：待签名，1：签署成功，2：签署失败， 3：已过期
	 */
	WAITING_SIGNATURE(0, "待签名"),
	SIGNING(1, "签署中"),
	SIGNATURE_SUCCESS(2, "签署成功"),
	SIGNATURE_FAIL(3, "签署失败"),
	EXPIRED(4, "已过期"),
	;

	private Integer code;

	private String value;

	public static String getValueByCode(Integer code) {
		for (ContractStatusEnum contractStatusEnum : ContractStatusEnum.values()) {
			if (Objects.equals(code, contractStatusEnum.getCode())) {
				return contractStatusEnum.getValue();
			}
		}
		return null;
	}

	public static Boolean checkCodeIsExist(Integer code) {
		return StringUtils.isNotBlank(ContractStatusEnum.getValueByCode(code));
	}
}
