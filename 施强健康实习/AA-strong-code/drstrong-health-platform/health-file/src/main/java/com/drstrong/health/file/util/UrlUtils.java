package com.drstrong.health.file.util;

public class UrlUtils {
    /**
     * 获取url中后半部分字符串（域名之后的字符串，首字符不含/）
     *
     * @param urlString
     * @return
     */
    public static String getSecondPart(String urlString){
        String protocol = getProtocolPart(urlString);
        String newStr = urlString.replace(String.format("%s://",protocol), "");
        int of = newStr.indexOf("/");
        int length = newStr.length();
        return newStr.substring(of + 1, length);
    }

    /**
     * 获取url协议头
     *
     * @param urlString
     * @return
     */
    public static String getProtocolPart(String urlString){
        if (urlString == null) {
            throw new NullPointerException("url cannot be null");
        }
        String reg = "(https?|ftp|file)://[-A-Za-z0-9+&@#/%?=~_|!:,.;]+[-A-Za-z0-9+&@#/%=~_|]";
        if (!urlString.matches(reg)) {
            throw new IllegalArgumentException(String.format("%s is not a url", urlString));
        }
        String[] splits = urlString.split(":");
        String protocol = splits[0];
        return protocol;
    }


}
