package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * @Auther: lw
 * @Date: 2020/6/18
 * @Description:
 */
public class SignUtil {
    private static final List<String> SIGN_HEADER_LIST = Arrays.asList("X-Ca-Key", "X-Ca-Nonce", "X-Ca-Timestamp", "X-Content-MD5", "X-Service-Id", "X-Service-Method");

    public SignUtil() {
    }

    public static String sign(String secret, Map<String, String> headers) {
        try {
            Mac hmacSha256 = Mac.getInstance("HmacSHA256");
            byte[] keyBytes = secret.getBytes("UTF-8");
            hmacSha256.init(new SecretKeySpec(keyBytes, 0, keyBytes.length, "HmacSHA256"));
            return new String(Base64.encodeBase64(hmacSha256.doFinal(buildHeaders(headers, SIGN_HEADER_LIST).getBytes("UTF-8"))), "UTF-8");
        } catch (Exception var4) {
            throw new RuntimeException(var4);
        }
    }

    public static String buildHeaders(Map<String, String> headers, List<String> signHeaderList) {
        List<String> sbList = new ArrayList();
        if (null != signHeaderList && null != headers) {
            Map<String, String> sortMap = new TreeMap();
            sortMap.putAll(headers);
            StringBuilder signHeadersStringBuilder = new StringBuilder();
            Iterator var5 = sortMap.entrySet().iterator();

            while(var5.hasNext()) {
                Map.Entry<String, String> header = (Map.Entry)var5.next();
                if (isHeaderToSign((String)header.getKey(), signHeaderList)) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(((String)header.getKey()).toLowerCase());
                    sb.append(":");
                    if (!StringUtils.isBlank((CharSequence)header.getValue())) {
                        sb.append((String)header.getValue());
                    }

                    sbList.add(sb.toString());
                    if (0 < signHeadersStringBuilder.length()) {
                        signHeadersStringBuilder.append(",");
                    }

                    signHeadersStringBuilder.append(((String)header.getKey()).toLowerCase());
                }
            }

            headers.put("X-Ca-Signature-Headers", signHeadersStringBuilder.toString());
        }

        return StringUtils.join(sbList, "&");
    }

    private static boolean isHeaderToSign(String headerName, List<String> signHeaderList) {
        if (StringUtils.isBlank(headerName)) {
            return false;
        } else if (headerName.startsWith("X-Ca-")) {
            return true;
        } else {
            if (null != signHeaderList) {
                Iterator var2 = signHeaderList.iterator();

                while(var2.hasNext()) {
                    String signHeaderPrefix = (String)var2.next();
                    if (headerName.equalsIgnoreCase(signHeaderPrefix)) {
                        return true;
                    }
                }
            }

            return false;
        }
    }

    public static void main(String[] args) {
        String secret = "1234567890123456";
        Map<String, String> headers = new HashMap();
        headers.put("X-Service-Id", "eh.organ");
        headers.put("X-Service-Method", "");
        headers.put("X-Ca-Key", "hello");
        headers.put("X-Ca-Timestamp", String.valueOf(System.currentTimeMillis()));
        headers.put("X-Ca-Nonce", UUID.randomUUID().toString());
        headers.put("X-Content-MD5", UUID.randomUUID().toString());
        System.out.println(sign(secret, headers));
    }
}