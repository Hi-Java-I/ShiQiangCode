package com.naiterui.ehp.bs.cms.modules.supervision.utils;



import org.apache.commons.lang3.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description:
 */
public class FileAuth {
    private static FileAuth instance;
    private final SecretKeySpec secretKey;
    private String accessKey;

    public FileAuth(String accessKey, String secret) {
        if (!isNullOrEmpty(accessKey) && !isNullOrEmpty(secret)) {
            byte[] sk = utf8Bytes(secret);
            SecretKeySpec secretKeySpec = new SecretKeySpec(sk, "HmacSHA1");
            this.accessKey = accessKey;
            this.secretKey = secretKeySpec;
            instance = this;
        } else {
            throw new IllegalArgumentException("empty key or secret");
        }
    }

    public static FileAuth instance() {
        if (instance == null) {
            throw new IllegalStateException("FileAuth not setup,please check");
        } else {
            return instance;
        }
    }

    private static String encodeToString(byte[] data) {
        return Base64.encodeToString(data, 10);
    }

    public static byte[] decode(String data) {
        return Base64.decode(data, 10);
    }

    private static boolean isNullOrEmpty(String s) {
        return s == null || "".equals(s);
    }

    private static byte[] utf8Bytes(String data) {
        return data.getBytes(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
//        FileAuth fileAuth = new FileAuth("accessKey", "secret");
//        String uptk = fileAuth.createUploadToken("other-doc");
//        System.out.println(uptk);
//        String token = fileAuth.createToken("5dbf93147826c67027c438bf", 3600L);
//        System.out.println(token);
//        System.out.println(fileAuth.createTokens("a,b,c", 3600L));
//        System.out.println(fileAuth.createTokensByListStr("[\"a\",\"b\"]", 3600L));
//        System.out.println(fileAuth.createTokensByListStr("[1,2]", 3600L));
    }

    public String getAccessKey() {
        return this.accessKey;
    }

    private Mac createMac() {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(this.secretKey);
            return mac;
        } catch (GeneralSecurityException var3) {
            var3.printStackTrace();
            throw new IllegalArgumentException(var3);
        }
    }

    public String sign(byte[] data) {
        Mac mac = this.createMac();
        return encodeToString(mac.doFinal(data));
    }

    public String sign(String data) {
        return this.sign(utf8Bytes(data));
    }

    private boolean isTimeExpired(long expireTime) {
        long nowTime = System.currentTimeMillis() / 1000L;
        return nowTime > expireTime;
    }

    public String createToken(String fileId, long expires) {
        if (instance == null) {
            return null;
        } else {
            long deadline = System.currentTimeMillis() / 1000L + expires;
            String sign = this.sign(fileId + "?" + deadline);
            return StringUtils.join(new Object[]{deadline, this.accessKey, sign}, ":");
        }
    }

    private String createTokens(String fileIds, long expires) {
        String[] keys = StringUtils.split(fileIds, ',');
        String[] tokens = new String[keys.length];

        for(int i = 0; i < keys.length; ++i) {
            tokens[i] = this.createToken(keys[i], expires);
        }

        return StringUtils.join(tokens, ",");
    }

    private String createTokensByListStr(String fileIdListStr, long expires) {
        List<Object> fileIdList = (List) JSONUtils.parse(fileIdListStr, List.class);
        List<String> strList = new ArrayList();
        Iterator var6 = fileIdList.iterator();

        while(var6.hasNext()) {
            Object o = var6.next();
            strList.add(String.valueOf(o));
        }

        return JSONUtils.toString(this.createTokens((List)strList, expires));
    }

    private List<String> createTokens(List<String> fileIdList, long expires) {
        List<String> list = new ArrayList();
        Iterator var5 = fileIdList.iterator();

        while(var5.hasNext()) {
            String s = (String)var5.next();
            list.add(this.createToken(s, expires));
        }

        return list;
    }

    public String createUploadToken(String bucket) {
        Map<String, Object> policy = new HashMap();
        policy.put("scope", bucket);
        policy.put("deadline", System.currentTimeMillis() / 1000L + 3600L);
        return this.createUploadToken(bucket, policy);
    }

    public String createUploadToken(String bucket, long expires) {
        Map<String, Object> policy = new HashMap();
        policy.put("scope", bucket);
        policy.put("deadline", System.currentTimeMillis() / 1000L + expires);
        return this.createUploadToken(bucket, policy);
    }

    public String createUploadToken(String bucket, Map<String, Object> policy) {
        String sign = this.sign(JSONUtils.toString(policy));
        return this.accessKey + ':' + sign + ':' + encodeToString(utf8Bytes(JSONUtils.toString(policy)));
    }
}