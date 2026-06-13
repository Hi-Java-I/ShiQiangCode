package com.drstrong.health.user.utils;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.DES;
import cn.hutool.crypto.symmetric.SymmetricAlgorithm;
import org.springframework.stereotype.Component;


/**
 * @author zzw
 * @since
 */
@Component
public class DoctorHelperUtil {

    /**
     * 根据KEY生成DES
     */
    public static DES getDes(String key) {
        return SecureUtil.des(
                SecureUtil.generateKey(SymmetricAlgorithm.DES.getValue(), key.getBytes()).getEncoded());
    }

    /**
     * 获取加密后信息
     *
     * @param plainText 明文
     * @return 加密后信息
     */
    public static String getEncryptData(String key, String plainText) {
        return getDes(key).encryptHex(plainText);
    }

    /**
     * 获取解密后信息
     *
     * @param cipherText 密文
     * @return 解密后信息
     */
    public static String getDecryptData(String key, String cipherText) {
        return getDes(key).decryptStr(cipherText);
    }
}
