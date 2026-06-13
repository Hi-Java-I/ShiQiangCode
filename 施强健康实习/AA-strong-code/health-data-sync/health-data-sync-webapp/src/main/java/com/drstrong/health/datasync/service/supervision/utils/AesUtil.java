package com.drstrong.health.datasync.service.supervision.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

/**
 * aes加解密
 *
 * @author chenli
 * @date 2021-07-01 6:44 下午
 **/
@Slf4j
public class AesUtil {

    private static final String DEFAULT_ENCODING = "UTF-8";
    private static final String PADDING = "AES/ECB/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";

    /**
     * 加密
     * @param content
     * @param encryptKey
     * @param padding
     * @return
     */
    public static String encrypt(String content, String encryptKey,String padding) {
        if(StringUtils.isBlank(padding)){
            padding = PADDING;
        }
        if (content != null && encryptKey != null) {
            try {
                Cipher cipher = Cipher.getInstance(padding);
                cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptKey.getBytes(DEFAULT_ENCODING), KEY_ALGORITHM));
                return Base64.encodeBase64String(cipher.doFinal(content.getBytes(DEFAULT_ENCODING)));
            } catch (Exception var3) {
                log.error("加密异常, 加密前内容: {}, 加密key: {}", new Object[]{content, encryptKey, var3});
                return null;
            }
        } else {
            throw new IllegalArgumentException("加密内容 content 和 encryptKey 不能为 null");
        }
    }

    /**
     * 加密
     * @param content
     * @param encryptKey
     * @return
     */
    public static String encrypt(String content, String encryptKey) {
        if (content != null && encryptKey != null) {
            try {
                Cipher cipher = Cipher.getInstance(PADDING);
                cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptKey.getBytes(DEFAULT_ENCODING), KEY_ALGORITHM));
                return Base64.encodeBase64String(cipher.doFinal(content.getBytes(DEFAULT_ENCODING)));
            } catch (Exception var3) {
                log.error("加密异常, 加密前内容: {}, 加密key: {}", new Object[]{content, encryptKey, var3});
                return null;
            }
        } else {
            throw new IllegalArgumentException("加密内容 content 和 encryptKey 不能为 null");
        }
    }

    /**
     * 解密
     * @param content
     * @param decryptKey
     * @param padding
     * @return
     */
    public static String decrypt(String content, String decryptKey,String padding) {
        if(StringUtils.isBlank(padding)){
            padding = PADDING;
        }
        if (content != null && decryptKey != null) {
            try {
                Cipher cipher = Cipher.getInstance(padding);
                cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(decryptKey.getBytes(DEFAULT_ENCODING), KEY_ALGORITHM));
                byte[] bytes = java.util.Base64.getDecoder().decode(content);
                bytes = cipher.doFinal(bytes);
                return new String(bytes, DEFAULT_ENCODING);
            } catch (Exception var4) {
                log.error("解密异常, 解密前内容: {}, 解密key: {}", new Object[]{content, decryptKey, var4});
                return null;
            }
        } else {
            throw new IllegalArgumentException("解密内容或解密key不能为null");
        }
    }

    /**
     * 解密
     * @param content
     * @param decryptKey
     * @return
     */
    public static String decrypt(String content, String decryptKey) {
        if (content != null && decryptKey != null) {
            try {
                Cipher cipher = Cipher.getInstance(PADDING);
                cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(decryptKey.getBytes(DEFAULT_ENCODING), KEY_ALGORITHM));
                byte[] bytes = java.util.Base64.getDecoder().decode(content);
                bytes = cipher.doFinal(bytes);
                return new String(bytes, DEFAULT_ENCODING);
            } catch (Exception var4) {
                log.error("解密异常, 解密前内容: {}, 解密key: {}", new Object[]{content, decryptKey, var4});
                return null;
            }
        } else {
            throw new IllegalArgumentException("解密内容或解密key不能为null");
        }
    }

    /**
     * 解密
     * @param content
     * @param key
     * @param padding
     * @return
     */
    public static String decrypt(byte[] content, byte[] key,String padding) {
        if(StringUtils.isBlank(padding)){
            padding = PADDING;
        }
        if (content != null && key != null) {
            try {
                Cipher cipher = Cipher.getInstance(padding);
                cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, KEY_ALGORITHM));
                byte[] bytes = cipher.doFinal(content);
                return new String(bytes, DEFAULT_ENCODING);
            } catch (Exception var4) {
                log.error("解密异常,解密key: {}", new Object[]{key, var4});
                return null;
            }
        } else {
            throw new IllegalArgumentException("解密内容或解密key不能为null");
        }
    }

    public static void main(String[] args) {
        System.err.println(encrypt("[{\"organID\":\"56304723233010211A5181\",\"unitID\":\"79E050D0-3009-48EA-825A-00C93F8286B9\",\"organName\":\"杭州市妇产科医院(杭州市妇幼保健院)\",\"bussID\":33363,\"subjectCode\":\"05\",\"subjectName\":\"妇产科\",\"doctorCertID\":\"330105202310232616\",\"doctorName\":\"李勇裴\",\"patientCertTy\":\"1\",\"patientCertID\":\"339005199711023426\",\"patientName\":\"李思琪\",\"sex\":\"女\",\"mobile\":null,\"consultationType\":\"1\",\"consultationAttribute\":\"1\",\"answerFlag\":\"1\",\"platForm\":\"03\",\"updateTime\":\"1698139491066\"}]","719b72e5e14946cd","AES/ECB/PKCS5Padding"));
    }
}
