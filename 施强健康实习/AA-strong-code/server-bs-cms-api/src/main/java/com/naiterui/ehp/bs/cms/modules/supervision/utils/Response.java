package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * @Auther: lw
 * @Date: 2020/6/18
 * @Description:
 */
public class Response {
    private int statusCode;
    private String contentType;
    private String requestId;
    private String caErrorMsg;
    private String errorMessage;
    private Map<String, String> headers;
    private String body;
    private JSONResponseBean jsonResponseBean;

    public boolean isSuccess() {
        return 200 == this.statusCode && this.jsonResponseBean != null && 200 == this.jsonResponseBean.getCode();
    }

    public Response() {
    }

    public int getStatusCode() {
        return this.statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getContentType() {
        return this.contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getErrorMessage() {
        return this.jsonResponseBean != null && !"200".equals(this.jsonResponseBean.getCode()) ? this.jsonResponseBean.getMsg() : null;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Map<String, String> getHeaders() {
        return this.headers;
    }

    public String getHeader(String key) {
        return null != this.headers ? (String)this.headers.get(key) : null;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public void setHeader(String key, String value) {
        if (null == this.headers) {
            this.headers = new HashMap();
        }

        this.headers.put(key, value);
    }

    public String getBody() {
        return this.body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public JSONResponseBean getJsonResponseBean() {
        return this.jsonResponseBean;
    }

    public void setJsonResponseBean(JSONResponseBean jsonResponseBean) {
        this.jsonResponseBean = jsonResponseBean;
    }

    public String getCaErrorMsg() {
        return this.caErrorMsg;
    }

    public void setCaErrorMsg(String caErrorMsg) {
        this.caErrorMsg = caErrorMsg;
    }
}