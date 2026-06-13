/**
 * 
 */
package com.naiterui.ehp.bs.doctor.enums;

/**
 * @author Ldl 
 * @since 1.0.0
 */
public enum CaVoucherApplyException {

    USER_ALREADY_REGISTERED (206002, "用户手机号已注册");

    private int code;
    private String message;

    /**
     * 构造函数
     */
    CaVoucherApplyException(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
