package com.naiterui.ehp.bs.patient.vo.remote;

import java.util.List;

/**
 * 远程掉用返回结果VO
 * <P>File name : ResponseObject.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年8月19日 </P>
 */
public class ResponseObject<T> {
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
    private List<T> data;

    public int getCode() {
        return this.code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return this.msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public List<T> getData() {
        return this.data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }
}
