package com.naiterui.ehp.bs.patient.vo.patient;

import java.util.List;

import com.naiterui.ehp.bp.support.message.MessageContext;

public class B2CBalanceResponse implements java.io.Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1259787714744947023L;

    /**
     * 状态码
     * 0：表示正常
     * 其余数值表示出现错误，该值对应ExceptionCode中定义的异常码
     */
    private int code;

    /**
     * 信息内容
     */
    private String msg;

    /**
     * 数据信息
     */
    private List<B2cBalanceInfo> data;

    /**
     *
     */
    public B2CBalanceResponse() {
        this.code = 0;
        this.msg = "success";
    }

    /**
     * @param code
     * @param data
     */
    public B2CBalanceResponse(int code, List<B2cBalanceInfo> data) {
        this(code, MessageContext.message(code), data);
    }

    /**
     * @param code
     * @param message
     * @param data
     */
    public B2CBalanceResponse(int code, String message, List<B2cBalanceInfo> data) {
        super();
        this.code = code;
        this.msg = message;
        this.data = data;
    }

    /**
     * @return String 取得域 message 的方法。
     */
    public String getMsg() {
        return this.msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    /**
     * @return List<?> 取得域 data 的方法。
     */
    public List<B2cBalanceInfo> getData() {
        return this.data;
    }

    /**
     * @param data 对域 data 的设置方法.
     */
    public void setData(List<B2cBalanceInfo> data) {
        this.data = data;
    }

    /**
     * @return int 取得域 code 的方法。
     */
    public int getCode() {
        return this.code;
    }

    /**
     * @param code 对域 code 的设置方法.
     */
    public void setCode(int code) {
        this.code = code;
    }
}
