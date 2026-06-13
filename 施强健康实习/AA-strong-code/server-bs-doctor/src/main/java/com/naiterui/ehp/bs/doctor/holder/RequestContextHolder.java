package com.naiterui.ehp.bs.doctor.holder;

import com.alibaba.ttl.TransmittableThreadLocal;

import java.util.Map;

public class RequestContextHolder {
    private static final TransmittableThreadLocal<Map<String, String>> contextHolder = new TransmittableThreadLocal<>();

    public static void setHeaders(Map<String, String> headers) {
        contextHolder.set(headers);
    }

    public static Map<String, String> getHeaders() {
        return contextHolder.get();
    }

    public static void clear() {
        contextHolder.remove();
    }
}
