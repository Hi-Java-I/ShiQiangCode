package com.naiterui.ehp.bs.patient.utils;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;

import javax.servlet.http.HttpServletRequest;

public class RequestParamsUtils {

    private static final String SIGN = "sign";

    /**
     * 请求参数排序
     * @param request
     * @return
     */
    public static String getRequestParamsContent(HttpServletRequest request) {
        return mapFormatString(formatMap(request));
    }

    /**
     * 请求参数排序
     * @param request
     * @return
     */
    public static Map<String, String> formatMap(HttpServletRequest request) {
        Map<String, String> treeParams = new TreeMap<>();
        Map<String, String[]> params = request.getParameterMap();
        Set<Entry<String, String[]>> entries = params.entrySet();
        for (Entry<String, String[]> entry : entries) {
            treeParams.put(entry.getKey(), entry.getValue()[0]);
        }
        return treeParams;
    }

    /**
     * Map转换为String
     * @param params
     * @param key
     * @return
     */
    public static String mapFormatString(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        Set<Entry<String, String>> entries = params.entrySet();
        for (Entry<String, String> entry : entries) {
            if (SIGN.equals(entry.getKey())) {
                continue;
            }
            sb.append(entry.getKey());
            sb.append("=");
            sb.append(entry.getValue());
            sb.append("&");

        }
        return sb.toString();
    }
}
