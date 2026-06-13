package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Auther: lw
 * @Date: 2020/6/18
 * @Description:
 */
public class Request {
    private String apiUrl;
    private String appKey;
    private String appSecret;
    private String encodingAesKey;
    private Map<String, String> headers;
    private List<Object> bodys;
    private String stringBody;

    public Request() {
    }

    public Request(String serviceId, String method, List<Object> bodys) {
        this.appKey = this.appKey;
        this.appSecret = this.appSecret;
        this.bodys = bodys;
        this.headers = new HashMap();
        this.headers.put("X-Ca-Key", this.appKey);
        this.headers.put("X-Service-Id", serviceId);
        this.headers.put("X-Service-Method", method);
    }

    public String getAppKey() {
        return this.appKey;
    }

    public void setAppKey(String appKey) {
        this.appKey = appKey;
    }

    public String getAppSecret() {
        return this.appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public Map<String, String> getHeaders() {
        return this.headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public List<Object> getBodys() {
        return this.bodys;
    }

    public void setBodys(List<Object> bodys) {
        this.bodys = bodys;
    }

    public String getStringBody() {
        return this.stringBody;
    }

    public void setStringBody(String stringBody) {
        this.stringBody = stringBody;
    }

    public String getEncodingAesKey() {
        return this.encodingAesKey;
    }

    public void setEncodingAesKey(String encodingAesKey) {
        this.encodingAesKey = encodingAesKey;
    }

    public String getApiUrl() {
        return this.apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public void addHeader(String name, String value) {
        if (this.headers == null) {
            this.headers = new HashMap();
        }

        this.headers.put(name, value);
    }
}