package com.drstrong.health.uaa.constant;

/**
 * <p>
 * 支付宝相关常量
 * </p>
 *
 * @author xushaohua
 * @since 2023-1-4
 */
public class AliPayConstant {

    /**
     * 授权码
     */
    public static final String GRANT_TYPE_AUTHORIZATION_CODE = "authorization_code";

    /**
     * 支付宝请求地址
     */
    public static final String SERVER_URL = "https://openapi.alipay.com/gateway.do";

    /**
     * appId
     */
    public static final String APP_ID = "app_id";

    /**
     * format格式 JSON
     */
    public static final String FORMAT_JSON = "json";

    /**
     * 编码格式GBK
     */
    public static final String CHARSET_GBK = "GBK";

    /**
     * 编码格式UTF-8
     */
    public static final String CHARSET_UTF8 = "UTF-8";

    /**
     * 加密方式 RSA2
     */
    public static final String SIGN_TYPE_RSA2 = "RSA2";

    /**
     * 加密方式 AES
     */
    public static final String SIGN_TYPE_AES = "AES";

    /**
     * 解密参数key：sign
     */
    public static final String KEY_SIGN = "sign";

    /**
     * 解密参数key：encryptedData
     */
    public static final String KEY_ENCRYPTED_DATA = "encryptedData";

    /**
     * 解密参数key：sign
     */
    public static final String KEY_RESPONSE = "response";

    /**
     * 是否加密前缀标识 ：大括号开始
     */
    public static final String DATA_ENCRYPTED_PREFIX = "{";

    /**
     * 双引号
     */
    public static final String QUOTATION = "\"";


}
