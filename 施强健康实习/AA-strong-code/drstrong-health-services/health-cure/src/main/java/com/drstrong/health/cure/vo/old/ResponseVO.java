package com.drstrong.health.cure.vo.old;

import lombok.Data;

import java.util.List;

@Data
public class ResponseVO<T> {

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
}
