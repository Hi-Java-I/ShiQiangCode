package com.drstrong.health.user.utils;

import cn.hutool.crypto.digest.MD5;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

import java.util.Map;

/**
 * 签名校验
 * @author guoyongxiang
 * @since 2.9.0
 */
@Slf4j
public class SignatureVerifyUtil {
    public static final String TIMESTAMP_PARAM = "t";
    /** 签名秘钥 */
    private static final String SECRET_KEY = "wu268m4iu8phczre4b";
    /** 签名链接有效期 */
    private static final Long EXPIRE = 60 * 1000L;

    public static boolean verifySign(Map<String, Object> params, String reqSign) {
        // 校验有效期
        Long t = (Long) params.get(TIMESTAMP_PARAM);
        Long nowTime = System.currentTimeMillis();
        Long expiredAt = EXPIRE + t;
        if (nowTime + 1000 <= t || nowTime > expiredAt) {
            log.warn("请求已失效t:{}, expiredAt:{}", t, expiredAt);
            return false;
        }

        // 校验签名
        String[] paramArr = params.keySet().toArray(new String[] {});
        Arrays.sort(paramArr);

        StringBuilder bd = new StringBuilder();
        for (String param : paramArr) {
            bd.append(param).append("=").append(params.get(param)).append("&");
        }
        String str = bd.substring(0, bd.length() - 1);
        String sign = MD5.create().digestHex(str + SECRET_KEY);
        return sign.equalsIgnoreCase(reqSign);
    }
}
