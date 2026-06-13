package com.drstrong.health.third.party.his.model;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.third.party.his.utils.HisHttpUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Optional;

/**
 * his 支付统一返回值
 *
 * @author liuqiuyi
 * @date 2023/2/27 16:47
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class HisResult implements Serializable {
	private static final long serialVersionUID = -6710919367351867473L;
	public static final String NO = "NO";

	private String appId;

	private String timestamp;

	private String encryptMethod;

	private String encrypt;

	private String signMethod;

	private String sign;

	private String version;

	private Integer code;

	private Boolean success;

	private String message;

	public static <T> HisResult success(T result) {
		HisHttpUtils hisHttpUtils = SpringUtil.getBean(HisHttpUtils.class);
		return HisResult.builder()
				.appId(Optional.ofNullable(hisHttpUtils).map(HisHttpUtils::getAppId).orElse(""))
				.timestamp(DateUtil.getCurrentFormatDateTime())
				.encryptMethod(NO)
				.encrypt(JSONUtil.toJsonStr(result))
				.signMethod(NO)
				.sign(CharSequenceUtil.EMPTY)
				.version(HisHttpUtils.VERSION)
				.code(HisHttpUtils.SUCCESS_CODE)
				.success(Boolean.TRUE)
				.message(CharSequenceUtil.EMPTY)
				.build();
	}

	public static HisResult fail(String errorMessage) {
		HisHttpUtils hisHttpUtils = SpringUtil.getBean(HisHttpUtils.class);
		return HisResult.builder()
				.appId(Optional.ofNullable(hisHttpUtils).map(HisHttpUtils::getAppId).orElse(""))
				.timestamp(DateUtil.getCurrentFormatDateTime())
				.encryptMethod(NO)
				.encrypt(CharSequenceUtil.EMPTY)
				.signMethod(NO)
				.sign(CharSequenceUtil.EMPTY)
				.version(HisHttpUtils.VERSION)
				.code(500)
				.success(Boolean.FALSE)
				.message(errorMessage)
				.build();
	}
}
