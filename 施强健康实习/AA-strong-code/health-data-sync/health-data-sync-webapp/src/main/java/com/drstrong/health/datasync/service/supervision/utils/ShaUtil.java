package com.drstrong.health.datasync.service.supervision.utils;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * sha加密
 *
 * @author chenli
 * @date 2021-09-02 3:42 下午
 **/
public class ShaUtil {

    private static String HMAC_SHA_256 = "HmacSHA256";

    private static String SHA_1 = "SHA1";

    private static final char[] DIGITS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};

    private static char[] encodeHex(byte[] data) {
        int l = data.length;
        char[] out = new char[l << 1];
        int i = 0;

        for(int var4 = 0; i < l; ++i) {
            out[var4++] = DIGITS[(240 & data[i]) >>> 4];
            out[var4++] = DIGITS[15 & data[i]];
        }

        return out;
    }

    /**
     * HmacSHA256 加密返回二进制数组
     * @param content
     * @param secret
     * @return
     */
    public static byte[] hmacSHA256Encrypt(String content,String secret) throws Exception {
        Mac mac = Mac.getInstance(HMAC_SHA_256);
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),HMAC_SHA_256);
        mac.init(keySpec);
        byte[] bytes = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
        return bytes;
    }

    /**
     * HmacSHA256 加密返回十六进制字符串
     * @param content
     * @param secret
     * @return
     * @throws Exception
     */
    public static String hmacSHA256EncryptToHex(String content,String secret) throws Exception {
        return new String(encodeHex(hmacSHA256Encrypt(content,secret)));
    }

    /**
     * HmacSHA256 加密返回base64字符串
     * @param content
     * @param secret
     * @return
     * @throws Exception
     */
    public static String hmacSHA256EncryptToBase64(String content,String secret) throws Exception {
        return new String(Base64.encodeBase64(hmacSHA256Encrypt(content,secret)));
    }

    /**
     * SHA1 加密返回二进制数组
     * @param content
     * @return
     */
    public static byte[] sha1Encrypt(String content) throws Exception {
        MessageDigest md = MessageDigest.getInstance(SHA_1);
        byte[] bytes = md.digest(content.getBytes(StandardCharsets.UTF_8));
        return bytes;
    }

    /**
     * SHA1 加密返回十六进制字符串
     * @param content
     * @return
     * @throws Exception
     */
    public static String sha1EncryptToHex(String content) throws Exception {
        return new String(encodeHex(sha1Encrypt(content)));
    }

    /**
     * SHA1 加密返回base64字符串
     * @param content
     * @return
     * @throws Exception
     */
    public static String sha1EncryptToBase64(String content) throws Exception {
        return new String(Base64.encodeBase64(sha1Encrypt(content)));
    }

    public static void main(String[] args) throws Exception {
        System.err.println(sha1EncryptToHex("9FC5D689D6D9161D48F310A72D722737"));
        System.err.println(hmacSHA256EncryptToHex("9FC5D689D6D9161D48F310A72D722737","797E894C2B2F11ECA6A56805CAB59668"));
    }
}
