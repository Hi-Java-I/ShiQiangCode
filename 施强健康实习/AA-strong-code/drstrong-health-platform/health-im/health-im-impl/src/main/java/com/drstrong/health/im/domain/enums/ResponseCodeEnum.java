package com.drstrong.health.im.domain.enums;

public enum ResponseCodeEnum {
    SUCCESS(200,"成功"),
    FAIL(-1,"失败"),
    REGISTER_EM_USER_FAILED(900001,"注册环信账号失败"),
    EM_USER_ALREADY_EXISTS(900002,"用户已存在"),
    EM_USERNAME_NOT_VALID(900003,"用户名无效，需符合regex ^[a-z][0-9a-z-]{1,32}$"),
    EM_NOT_IN_GROUP(900404,"不在群聊中");

    private int code;
    private String msg;

    ResponseCodeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
