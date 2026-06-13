package com.drstrong.health.assistant.enums;

import lombok.Getter;

/**
 * 医助账户状态
 */
@Getter
public enum SubTaskTipEnum {
    FINISH(2,"子工单已完成，无法继续处理。"),
    NO_EFFECT(3,"子工单已失效，无法继续处理");
    /**
     * 账户状态
     */
    private Integer code;
    /**
     * 描述
     */
    private String desc;
    SubTaskTipEnum(int code, String desc){
        this.code=code;
        this.desc=desc;
    }
    public static String getDesc(Integer code){
        for (SubTaskTipEnum subTaskTipEnum : SubTaskTipEnum.values()) {
            if (subTaskTipEnum.getCode().equals(code)) {
                return subTaskTipEnum.getDesc();
            }
        }
        return null;
    }
}
