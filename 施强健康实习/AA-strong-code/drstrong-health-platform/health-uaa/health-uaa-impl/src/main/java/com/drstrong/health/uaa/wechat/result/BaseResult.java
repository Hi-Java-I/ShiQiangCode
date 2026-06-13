package com.drstrong.health.uaa.wechat.result;

import com.drstrong.health.uaa.wechat.exception.WeChatErrorCode;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.ReflectionToStringBuilder;

import java.io.Serializable;

/**
 * 微信api返回结果基本信息
 * @author zhoupeipei
 * @date 2019-06-12 14:22
 * @since 1.0.0
 */
public class BaseResult implements Serializable {
    private static final long serialVersionUID = -3942094213632620246L;
    /**
     * 异常码
     */
    @JsonProperty("errcode")
    private Integer errorcode;
    /**
     * 异常信息
     */
    @JsonProperty("errmsg")
    private String errmsg;

    public Integer getErrorcode() {
        return errorcode;
    }

    public void setErrorcode(Integer errorcode) {
        this.errorcode = errorcode;
    }

    public String getErrmsg() {
        return errmsg;
    }

    public void setErrmsg(String errmsg) {
        this.errmsg = errmsg;
    }

    public boolean successReturn() {
        return null == errorcode || WeChatErrorCode.CODE_OK_0.getCode() == errorcode;
    }

    @Override
    public String toString() {
        return ReflectionToStringBuilder.toString(this);
    }
}
