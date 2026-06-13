package com.drstrong.health.datasync.enums;

import cn.hutool.core.util.StrUtil;

/**
 * 老订单中一些固定的 string 类型的字符串转换为固定的 Long 用户 id
 *
 * @author liuqiuyi
 * @date 2022/11/24 11:03
 */
public enum OrderUserStrConvertEnum {
	/**
	 *
	 */
	CHINESE_SYSTEM("系统", 100L),
	SYSTEM("system", 99L),
	ADMIN("admin", 98L),
	INVOICING("进销存", 97L),
	WECHAT_PAY("微信支付", 96L),
	YT("英特", 95L),
	TJ("天江", 94L),
	ZK("振康", 93L),
	HOSPITAL_PATIENT("互联网医院患者", 92L),
	;

	public static Long getIdByName(String name) {
		for (OrderUserStrConvertEnum orderUserStrConvertEnum : OrderUserStrConvertEnum.values()) {
			if (StrUtil.equals(orderUserStrConvertEnum.getName(), name)) {
				return orderUserStrConvertEnum.getId();
			}
		}
		return 0L;
	}


	private String name;

	private Long id;

	OrderUserStrConvertEnum(String name, Long id) {
		this.name = name;
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
}

