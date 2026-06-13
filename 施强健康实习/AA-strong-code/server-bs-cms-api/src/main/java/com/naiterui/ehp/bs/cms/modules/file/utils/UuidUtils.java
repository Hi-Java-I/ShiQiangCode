package com.naiterui.ehp.bs.cms.modules.file.utils;

import java.util.UUID;

/**
 * uuid 工具类
 *
 * @author liuqiuyi
 * @date 2021/12/15 14:26
 */
public class UuidUtils {
	/**
	 * 获取 uuid
	 *
	 * @author liuqiuyi
	 * @date 2021/12/15 14:27
	 */
	public static String getNextId() {
		return UUID.randomUUID().toString().replace("-", "");
	}
}
