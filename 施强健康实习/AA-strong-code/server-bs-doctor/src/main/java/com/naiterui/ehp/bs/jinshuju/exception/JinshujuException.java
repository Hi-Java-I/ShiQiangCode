package com.naiterui.ehp.bs.jinshuju.exception;

import lombok.Getter;

/**
 * @author gaoliangliang
 */
@Getter
public class JinshujuException extends Exception {

    private int errorCode;
    private String errorMsg;

    /**
     *
     */
    public JinshujuException(JinshujuExceptionCodes errorCode) {
        super(errorCode.getExceptionMsg());
        this.errorCode = errorCode.getExceptionCode();
        this.errorMsg = errorCode.getExceptionMsg();
    }
}
