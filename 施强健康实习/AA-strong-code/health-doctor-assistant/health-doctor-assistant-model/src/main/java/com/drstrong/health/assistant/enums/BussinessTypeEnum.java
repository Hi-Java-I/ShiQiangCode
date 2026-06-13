package com.drstrong.health.assistant.enums;

import lombok.Getter;

/**
 * 复诊提醒失效/自动完成生成日志
 */
@Getter
public enum BussinessTypeEnum {
    DEAL_BEFORE_NO_EFFECT(1,"处理前失效"),
    DEAL_AFTER_NO_EFFECT(2,"处理后失效"),
    RESERVAT_COMPLETE(3,"预约单已完成/核销"),
    RESERVAT_CANCEL(4,"预约单已取消"),

    ;
    /**
     * 账户状态
     */
    private Integer code;
    /**
     * 描述
     */
    private String desc;

    BussinessTypeEnum(int accountStatus, String desc){
        this.code=accountStatus;
        this.desc=desc;
    }
}
