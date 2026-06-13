package com.naiterui.ehp.bs.cms.modules.supervision.utils;

import org.apache.poi.ss.formula.functions.T;

import javax.validation.constraints.NotNull;

/**
 * @Auther: lw
 * @Date: 2020/6/16
 * @Description:
 */
public class HisResponseTO {
    @NotNull
    private String msgCode;
    private String msg;
    private T data;
    public T body;

    public HisResponseTO() {
    }

    public String getMsgCode() {
        return this.msgCode;
    }

    public void setMsgCode(String msgCode) {
        this.msgCode = msgCode;
    }

    public String getMsg() {
        return ErrorMsgUtil.getErrorMsg(this.msg);
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return this.data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return "200".equals(this.msgCode);
    }

    public HisResponseTO setSuccess() {
        this.setMsgCode("200");
        return this;
    }

    public T getBody() {
        return this.body;
    }

    public void setBody(T body) {
        this.body = body;
    }
}