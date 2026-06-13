package com.naiterui.ehp.bs.cms.common.exception;

import lombok.Getter;

/**
 * 自定义异常
 */
@Getter
public class BusinessException extends Exception {

    private static final long serialVersionUID = -8348101452771953742L;

    private String msg;

    private int code = 500;


    public BusinessException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public BusinessException(int code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }

    public BusinessException(String msg, Throwable e) {
        super(msg, e);
        this.msg = msg;
    }

}
