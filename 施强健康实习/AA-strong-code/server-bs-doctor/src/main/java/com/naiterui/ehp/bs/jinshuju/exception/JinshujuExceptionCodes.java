package com.naiterui.ehp.bs.jinshuju.exception;

/**
 * @author gaoliangliang
 */
public enum JinshujuExceptionCodes {

    CALLBACK_NOT_COMPLETE(100000, "金数据回调数据不完整"),
    GET_FORM_UNKUNOW_ERROR(100001, "金数据表单结构获取异常"),
    ;

    private int exceptionCode;
    private String exceptionMsg;

    public int getExceptionCode() {
        return exceptionCode;
    }

    public String getExceptionMsg() {
        return exceptionMsg;
    }

    private JinshujuExceptionCodes(int exceptionCode, String exceptionMsg) {
        this.exceptionCode = exceptionCode;
        this.exceptionMsg = exceptionMsg;
    }

}
