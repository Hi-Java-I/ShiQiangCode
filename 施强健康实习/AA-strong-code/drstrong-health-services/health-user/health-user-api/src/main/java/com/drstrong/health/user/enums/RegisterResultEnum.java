package com.drstrong.health.user.enums;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RegisterResultEnum implements IBaseResult {
    USER_EXISTS("20000", "用户已存在"),
    USER_REGISTER_FAILED("20001", "向用户中台注册用户失败"),
    ACCOUNT_DATA_ERROR("20002", "账号数据异常，请联系客服处理"),
    EM_REGISTER_FAILED("20003", "环信注册失败"),
    ;
    private final String code;
    private final String message;

}
