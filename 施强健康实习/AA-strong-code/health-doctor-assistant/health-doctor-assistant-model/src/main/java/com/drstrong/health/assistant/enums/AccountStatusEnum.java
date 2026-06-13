package com.drstrong.health.assistant.enums;

import lombok.Getter;

/**
 * 医助账户状态
 */
@Getter
public enum AccountStatusEnum {
    DISABLE(0,"禁用"),
    ENABLE(1,"正常");
    /**
     * 账户状态
     */
    private int accountStatus;
    /**
     * 描述
     */
    private String desc;
    AccountStatusEnum(int accountStatus,String desc){
        this.accountStatus=accountStatus;
        this.desc=desc;
    }
}
