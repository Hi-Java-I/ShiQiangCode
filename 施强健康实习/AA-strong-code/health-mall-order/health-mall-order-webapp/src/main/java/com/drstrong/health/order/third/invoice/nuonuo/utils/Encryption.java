
package com.drstrong.health.order.third.invoice.nuonuo.utils;

import org.apache.commons.codec.binary.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESedeKeySpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;

/**
 * Created by guonan on 15/9/25.
 *
 *目前主流的加密方式有:
 *    对称加密  -->   AES、DES
 *    非对称加密 -->  RSA、DSA
 */
public class Encryption
{

    /**
     * 定义 加密算法,可用 DES,DESede,Blowfish
     */
    private static final String ALGORITHM = "DES";

    /**
     * 算法/模式/补码方式
     */
    public static final String ALGORITHM_DES = "DES/CBC/PKCS5Padding";

    // 加解密统一使用的编码方式
    private static final String ENCODING = "utf-8";

    /**
     *DES加密
     */
    public static String encrypt(String data, String keystr, String iv) throws Exception {
        Key deskey = null;
        SecretKeyFactory keyfactory = SecretKeyFactory.getInstance(ALGORITHM);
        SecretKeySpec spec = new SecretKeySpec(keystr.getBytes(ENCODING), ALGORITHM);
        IvParameterSpec ips = new IvParameterSpec(iv.getBytes());
        Cipher cipher = Cipher.getInstance(ALGORITHM_DES);
        cipher.init(Cipher.ENCRYPT_MODE, spec, ips);
        byte[] encryptData = cipher.doFinal(data.getBytes());
        return byteToHex(encryptData);
    }

    public static String byteToHex(byte[] bytes){
        String strHex = "";
        StringBuilder sb = new StringBuilder("");
        for (int n = 0; n < bytes.length; n++) {
            strHex = Integer.toHexString(bytes[n] & 0xFF);
            sb.append((strHex.length() == 1) ? "0" + strHex : strHex); // 每个字节由两个字符表示，位数不够，高位补0
        }
        return sb.toString().trim();
    }

    /**
     * DES解密
     */

    public static String decrypt(String data, String keystr, String iv) throws Exception {
        Key deskey = null;
        DESedeKeySpec spec = new DESedeKeySpec(keystr.getBytes());
        SecretKeyFactory keyfactory = SecretKeyFactory.getInstance(ALGORITHM);
        deskey = keyfactory.generateSecret(spec);
        Cipher cipher = Cipher.getInstance(ALGORITHM_DES);
        IvParameterSpec ips = new IvParameterSpec(iv.getBytes());
        cipher.init(Cipher.DECRYPT_MODE, deskey, ips);
        byte[] decryptData = cipher.doFinal(Base64.decodeBase64(data));
        return new String(decryptData, ENCODING);
    }

}