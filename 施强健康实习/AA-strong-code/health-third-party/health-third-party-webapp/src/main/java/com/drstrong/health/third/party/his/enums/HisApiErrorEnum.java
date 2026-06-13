package com.drstrong.health.third.party.his.enums;

import com.drstrong.health.common.enums.IBaseResult;

/**
 * HIS 交互定义的枚举类信息
 *
 * @author liuqiuyi
 * @date 2023/2/14 17:15
 */
public enum HisApiErrorEnum implements IBaseResult {
	/**
	 *
	 */
	USER_NO_EXIST("30001", "账户不存在或者被禁用"),
	ORDER_NO_EXIST("30002", "订单不存在或者已被取消"),
	PERMISSION_DENIED("30003", "无权查询当前订单"),
	RECOMM_IS_NULL("30004", "未查询到订单所属的处方信息,请联系技术人员"),
	ORDER_FREE_NO_EQUAL("30005", "订单金额和待支付金额不相等"),
	;

	private String code;

	private String message;

	HisApiErrorEnum(String code, String message) {
		this.code = code;
		this.message = message;
	}

	@Override
	public String getCode() {
		return code;
	}

	@Override
	public String getMessage() {
		return message;
	}
}
