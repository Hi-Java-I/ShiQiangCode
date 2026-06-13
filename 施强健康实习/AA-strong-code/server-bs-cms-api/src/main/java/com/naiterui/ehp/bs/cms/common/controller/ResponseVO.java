package com.naiterui.ehp.bs.cms.common.controller;

import lombok.Data;

/**
 * 通用数据响应对象
 * 用于service向controller的请求响应
 */
@Data
public class ResponseVO<T> {

    /**
     * 状态码
     * 0：表示正常
     * 其余数值表示出现错误，该值对应ExceptionCode中定义的异常码
     */
    private Integer code;

    /**
     * 信息内容
     */
    private String msg;

    /**
     * 数据信息
     */
    private T data;

}
