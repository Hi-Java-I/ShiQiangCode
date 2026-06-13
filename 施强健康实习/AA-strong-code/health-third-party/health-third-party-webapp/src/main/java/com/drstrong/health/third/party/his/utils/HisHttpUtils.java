package com.drstrong.health.third.party.his.utils;

import cn.hutool.core.text.StrFormatter;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.Mode;
import cn.hutool.crypto.SmUtil;
import cn.hutool.crypto.digest.SM3;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.third.party.model.his.vo.HisApiResponseCommonVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.log4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Iterator;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * @author liuqiuyi
 * @date 2023/2/9 14:01
 */
@Component
@Slf4j
public class HisHttpUtils {
	/**
	 * appId
	 */
	@Value("${his.appId}")
	private String appId;

	/**
	 * APP密钥
	 */
	@Value("${his.appSecret}")
	private String appSecret;

	/**
	 * his 的网关地址
	 */
	@Value("${his.gateway.url}")
	private String hisGatewayUrl;

	/**
	 * HIS 分配的机构 id
	 */
	@Value("${his.med.org.id}")
	private String medOrgId;

	@Value("${his.exec.weixin.flag:true}")
	private Boolean hisExecErrorWxFlag;

	/**
	 * 接口版本
	 */
	public static final String VERSION = "1.0.0";

	/**
	 * 加密类型
	 */
	private static final String ENCRYPT_METHOD = "SM4";

	/**
	 * 签名方式
	 */
	private static final String SIGN_METHOD = "SM3";

	/**
	 * 请求头
	 */
	private static final String CONTENT_TYPE = "Content-Type";

	/**
	 * json 格式
	 */
	private static final String APPLICATION_JSON = "application/json";


	/**
	 * 超时时间(毫秒)
	 */
	private static final Integer TIME_OUT = 10000;

	/**
	 * 响应正常的 code
	 */
	public static final Integer SUCCESS_CODE = 200;

	@Resource
	QiWeiMessageUtil qiWeiMessageUtil;


	/**
	 * 加密，针对sm3签名
	 *
	 * @param data 待加密字符串
	 * @return 已加密字符串
	 */
	public String encryptDataForSm3Sign(String data) {
		return encryptData(data, false, 1, appId, appSecret);
	}

	/**
	 * 加密
	 *
	 * @param data         待加密字符串
	 * @param keyUpperCase key是否转大写
	 * @param outType      输出类型，1输出urlEncode字符，2输出hex字符
	 * @param appId        AppId
	 * @param appSecret    App密钥
	 * @return 已加密字符串
	 */
	public String encryptData(String data, boolean keyUpperCase, int outType, String appId, String appSecret) {
		String encData = "";
		try {
			String firstKey = appId.substring(0, 16);
			if (keyUpperCase) {
				firstKey = firstKey.toUpperCase();
			}
			cn.hutool.crypto.symmetric.SM4 sm4 = new cn.hutool.crypto.symmetric.SM4(Mode.ECB.name(), "PKCS7Padding", StrUtil.utf8Bytes(firstKey));
			String encKey = sm4.encryptHex(appSecret);
			if (keyUpperCase) {
				encKey = encKey.toUpperCase();
			}
			String newKey = encKey.substring(0, 16);
			cn.hutool.crypto.symmetric.SM4 newSm4 = new cn.hutool.crypto.symmetric.SM4(Mode.ECB.name(), "PKCS7Padding", StrUtil.utf8Bytes(newKey));
			if (outType == 1) {
				byte[] encrypt = newSm4.encrypt(data);
				encData = Base64.getUrlEncoder().encodeToString(encrypt);
			} else if (outType == 2) {
				encData = newSm4.encryptHex(data);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return encData;
	}

	/**
	 * 获取待签名字符串
	 *
	 * @param data 接口参数
	 */
	public String getPlainStr(String data, JSONObject json) {
		Iterator<Map.Entry<String, Object>> iterator = json.entrySet().iterator();
		SortedMap<String, Object> params = new TreeMap<>();
		while (iterator.hasNext()) {
			Map.Entry<String, Object> entry = iterator.next();
			params.put(entry.getKey(), entry.getValue());
		}
		params.put("bizJson", data);

		iterator = params.entrySet().iterator();
		StringBuilder sb = new StringBuilder();
		while (iterator.hasNext()) {
			Map.Entry<String, Object> entry = iterator.next();
			String k = String.valueOf(entry.getKey());
			String v = String.valueOf(entry.getValue());
			sb.append(k).append(v);
		}
		sb.append(appSecret);
		return sb.toString();
	}

	/**
	 * @param plainStr 待签串
	 * @return 签名SM3
	 */
	public String signSm3(String plainStr) {
		try {
			System.out.println("plainStr:" + plainStr);
			SM3 sm3 = SmUtil.sm3();
			byte[] digest = sm3.digest(plainStr.getBytes(StandardCharsets.UTF_8));
			return Base64.getUrlEncoder().encodeToString(digest);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return "";
	}

	/**
	 * 解密，针对sm3签名
	 *
	 * @param encryptStr 密文
	 * @return 已解密字符串
	 */
	public String decryptDataForSm3Sign(String encryptStr) {
		return decryptData(encryptStr, false, appId, appSecret);
	}

	/**
	 * 解密
	 *
	 * @param encryptStr   密文
	 * @param keyUpperCase key是否转大写
	 * @param appId        AppId
	 * @param appSecret    App密钥
	 * @return 已解密字符串
	 */
	public String decryptData(String encryptStr, boolean keyUpperCase, String appId, String appSecret) {
		try {
			String firstKey = appId.substring(0, 16);
			if (keyUpperCase) {
				firstKey = firstKey.toUpperCase();
			}
			cn.hutool.crypto.symmetric.SM4 sm4 = new cn.hutool.crypto.symmetric.SM4(Mode.ECB.name(), "PKCS7Padding", StrUtil.utf8Bytes(firstKey));
			String encKey = sm4.encryptHex(appSecret);
			if (keyUpperCase) {
				encKey = encKey.toUpperCase();
			}
			String newKey = encKey.substring(0, 16);
			cn.hutool.crypto.symmetric.SM4 newSm4 = new cn.hutool.crypto.symmetric.SM4(Mode.ECB.name(), "PKCS7Padding", StrUtil.utf8Bytes(newKey));
			return newSm4.decryptStr(encryptStr);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return "";
	}

	/**
	 * 验签
	 *
	 * @param plainStr 待签串
	 * @param sign     签名
	 * @return 结果
	 */
	public boolean verifySm3(String plainStr, String sign) {
		return signSm3(plainStr).equals(sign);
	}

	public String getAppId() {
		return appId;
	}

	public String getMedOrgId() {
		return medOrgId;
	}

	/**
	 * 调用 his 接口，获取的返回值的为数据流
	 *
	 * @author liuqiuyi
	 * @date 2023/3/6 11:55
	 */
	public <T> String executeToByte(T data, String url) {
		String jsonData = setMedOrgId(data);
		try {
			return doExecute(jsonData, url);
		} catch (Exception e) {
			log.error("调用HIS接口失败,请求参数为:{},调用的url为:{}", jsonData, url, e);
			if (hisExecErrorWxFlag) {
				String errorMsg = StrFormatter.format("调用HIS异常,请关注日志!调用的URL为:{},异常概要为:{},traceId为：{}", url, e.toString(), MDC.get("traceId"));
				qiWeiMessageUtil.sendErrorMsg(errorMsg);
			}
			throw e;
		}
	}

	/**
	 * 调用 his 接口,加解签方法由 his 提供示例
	 *
	 * @author liuqiuyi
	 * @date 2023/2/9 15:45
	 */
	public <T, R> R execute(T data, String url, Class<R> beanClass) {
		String jsonData = setMedOrgId(data);
		try {
			String decrypt = doExecute(jsonData, url);
			// 判断具体接口对象的公共对象是否正确
			JSONObject jsonObject = JSONUtil.parseObj(decrypt);
			String result = jsonObject.getStr("result");
			if (ObjectUtil.notEqual(HisApiResponseCommonVO.SUCCESS, result)) {
				log.error("调用HIS接口返回成功,但是业务接口result为失败,请求的参数为:{},调用的url为:{},返回值为:{}", jsonData, url, decrypt);
				String errorMsg = StrFormatter.format("HIS接口返回值不为SUCCESS,失败信息为:{}", jsonObject.getStr("msg"));
				throw new BusinessException(errorMsg);
			}
			return JSONUtil.toBean(decrypt, beanClass);
		} catch (Exception e) {
			log.error("调用HIS接口失败,请求参数为:{},调用的url为:{}", jsonData, url, e);
			if (hisExecErrorWxFlag) {
				String errorMsg = StrFormatter.format("调用HIS异常,请关注日志!调用的URL为:{},异常概要为:{},traceId为：{}", url, e.toString(), MDC.get("traceId"));
				qiWeiMessageUtil.sendErrorMsg(errorMsg);
			}
			throw e;
		}
	}

	private <T> String setMedOrgId(T data){
		// 统一设置机构 id 字段
		return JSONUtil.parseObj(data).set("med_org_id", medOrgId).toString();
	}

	private String doExecute(String jsonData, String url) {
		log.info("调用HIS的url为:{},请求参数为:{}", url, jsonData);
		// 请求 HIS 接口
		String body = HttpRequest.post(hisGatewayUrl + url)
				.header(CONTENT_TYPE, APPLICATION_JSON)
				.charset("utf-8")
				.body(buildRequestParam(jsonData))
				.timeout(TIME_OUT)
				.execute()
				.body();
		if (StrUtil.isBlank(body)) {
			log.error("调用HIS接口返回值为空!请求参数为:{},调用的url为:{}", jsonData, url);
			throw new BusinessException("调用HIS接口返回值为空!");
		} else {
			log.info("调用HIS的URL为：{}，请求参数为:{},返回的body为:{}", url, jsonData, body);
		}
		JSONObject responseObject = JSONUtil.parseObj(body);
		String sign = responseObject.getStr("sign");
		String encrypt = responseObject.getStr("encrypt");
		Boolean success = responseObject.getBool("success");
		Integer code = responseObject.getInt("code");
		responseObject.remove("sign");
		responseObject.remove("encrypt");
		// 判断公共参数中的响应状态是否正常
		if (ObjectUtil.notEqual(Boolean.TRUE, success) || ObjectUtil.notEqual(SUCCESS_CODE, code)) {
			log.error("调用HIS接口返回失败,请求的参数为:{},调用的url为:{},返回值为:{}", jsonData, url, body);
			String errorMsg = StrFormatter.format("调用HIS接口成功,但是返回状态不是SUCCESS,失败信息为:{}", responseObject.getStr("message"));
			throw new BusinessException(errorMsg);
		}
		// 解密
		String decrypt = decryptDataForSm3Sign(encrypt);
		// 验签
		String plainStr = getPlainStr(decrypt, responseObject);
		if (!verifySm3(plainStr, sign)) {
			log.error("调用HIS接口得到的返回值验签失败,请求的参数为:{},调用的url为:{},返回值为:{}", jsonData, url, body);
			throw new BusinessException("调用HIS接口成功,但是返回值验签失败!");
		}
		log.info("调用HIS接口成功,解签通过,请求的url为:{},请求参数为:{},响应值为:{}", url, jsonData, decrypt);
		return decrypt;
	}

	private String buildRequestParam(String jsonData) {
		JSONObject params = new JSONObject();
		params.set("appId", appId);
		params.set("timestamp", DateUtil.getCurrentFormatDateTime());
		params.set("encryptMethod", ENCRYPT_METHOD);
		params.set("signMethod", SIGN_METHOD);
		params.set("version", VERSION);
		//签名
		params.set("sign", signSm3(getPlainStr(jsonData, params)));
		//加密
		params.set("encrypt", encryptDataForSm3Sign(jsonData));
		return params.toString();
	}

	public static void main(String[] args) {
		HisHttpUtils hisHttpUtils = new HisHttpUtils();

		String data = "{\"med_org_id\":\"123123\",\"diag_list_id\":\"121212\",\"diag_name\":\"上呼吸道疾病\",\"diag_code\":\"J39.900\",\"diag_type\":\"1\"}";
		JSONObject params = new JSONObject();
		params.set("appId", hisHttpUtils.appId);
		params.set("timestamp", System.currentTimeMillis());
		params.set("encryptMethod", ENCRYPT_METHOD);
		params.set("signMethod", SIGN_METHOD);
		params.set("version", VERSION);

		//签名
		String plainStr = hisHttpUtils.getPlainStr(data, params);
		System.out.println("待签名串：" + plainStr);
		String sign = hisHttpUtils.signSm3(plainStr);
		params.append("sign", sign);
		System.out.println("签名：" + plainStr);
		//加密
		String encrypt = hisHttpUtils.encryptDataForSm3Sign(data);
		System.out.println("加密数据：" + encrypt);
		params.append("encrypt", encrypt);
		System.out.println("请求参数：" + params.toString());

		//
		sign = params.getStr("sign");
		encrypt = params.getStr("encrypt");
		params.remove("sign");
		params.remove("encrypt");
		//解密
		String decrypt = hisHttpUtils.decryptDataForSm3Sign(encrypt);
		System.out.println("解密数据：" + encrypt);
		//验签
		plainStr = hisHttpUtils.getPlainStr(decrypt, params);
		System.out.println("待验签串：" + plainStr);
		boolean result = hisHttpUtils.verifySm3(plainStr, sign);
		System.out.println("验签结果：" + result);
	}
}
