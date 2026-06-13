package com.drstrong.health.third.party.tax.linlong.utils;

import com.drstrong.health.common.exception.BusinessException;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/15 15:21
 */
public class EncryptionUtils {
    private static final String AES_TYPE = "AES/CBC/PKCS5Padding";

    private EncryptionUtils() {

    }

    public static String encrypt(String plainText, String key) {
        try {
            Cipher cipher = Cipher.getInstance(AES_TYPE);
            byte[] dataBytes = plainText.getBytes(StandardCharsets.UTF_8);
            byte[] plaintext = new byte[dataBytes.length];
            System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key.getBytes(), "AES"), new IvParameterSpec(key.getBytes()));
            byte[] encrypted = cipher.doFinal(plaintext);
            return new String(Base64.getEncoder().encode(encrypted), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new BusinessException(e);
        }
    }

    public static String desEncrypt(String encryptData, String key) {
        try {
            Cipher cipher = Cipher.getInstance(AES_TYPE);
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key.getBytes(), "AES"), new IvParameterSpec(key.getBytes()));
            byte[] original = cipher.doFinal(Base64.getDecoder().decode(encryptData.getBytes(StandardCharsets.UTF_8)));
            return new String(original, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new BusinessException(e);
        }
    }
}
