package com.drstrong.health.third.party.his.utils;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;

@Slf4j
@Component
public class QiWeiMessageUtil {
	private static final List<String> MALL_ORDER_USER = Lists.newArrayList("18871476175");
	private static final HashMap<String, String> POST_JSON_HEADERS = new HashMap<>(2);

	static {
		POST_JSON_HEADERS.put("Content-Type", MediaType.APPLICATION_JSON_VALUE);
	}

	@Value("${qiwei.message.url}")
	private String qiWeiMessageUrl;

	/**
	 * 发送处理失败的消息
	 *
	 * @author liuqiuyi
	 * @date 2022/11/28 17:38
	 */
	public void sendErrorMsg(String errorMsg) {
		errorMsg = "【" + getEnv() + "】" + "【" + getProductName() + "】" + errorMsg;
		sendTextMsg(qiWeiMessageUrl, errorMsg, MALL_ORDER_USER);
	}

	/**
	 * 发送文本消息
	 *
	 * @author liuqiuyi
	 * @date 2022/11/28 17:42
	 */
	public void sendTextMsg(String url, String errorMsg, List<String> mobileList) {
		Assert.notBlank(url);
		Assert.notBlank(errorMsg);
		Assert.notEmpty(mobileList);

		JSONObject textObj = new JSONObject();
		textObj.put("content", errorMsg);
		textObj.put("mentioned_mobile_list", mobileList);

		JSONObject sendObj = new JSONObject();
		sendObj.put("msgtype", "text");
		sendObj.put("text", textObj);

		String result = HttpUtil.createPost(url).contentType("application/json").body(sendObj.toJSONString()).execute().body();
		log.info("调用企业微信发送机器人消息,调用的url:{},发送的信息为:{},消息接收者为:{},返回的结果为:{}", url, errorMsg, mobileList, result);
	}

	/**
	 * 获取运行环境
	 *
	 * @author liuqiuyi
	 * @date 2022/11/28 17:38
	 */
	public String getEnv() {
		String env;
		env = SpringUtil.getActiveProfile();
		if (StrUtil.isBlank(env)) {
			env = SpringUtil.getProperty("env");
		}
		return StrUtil.blankToDefault(env, "unknown");
	}

	/**
	 * 获取服务名称
	 *
	 * @author liuqiuyi
	 * @date 2023/2/13 16:51
	 */
	public String getProductName() {
		String env;
		env = SpringUtil.getApplicationName();
		if (StrUtil.isBlank(env)) {
			env = SpringUtil.getProperty("spring.application.name");
		}
		return StrUtil.blankToDefault(env, "unknown");
	}
}
