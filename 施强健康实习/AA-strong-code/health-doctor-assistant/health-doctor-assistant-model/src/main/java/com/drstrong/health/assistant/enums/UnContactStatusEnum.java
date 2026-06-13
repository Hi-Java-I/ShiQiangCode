package com.drstrong.health.assistant.enums;

import lombok.Getter;

/**
 * 复诊提醒工单-子代办/子工单确认无法联系状态
 */
@Getter
public enum UnContactStatusEnum {
    DISABLE(0,"默认"),
    ENABLE(1,"无法联系");
    /**
     * 子工单确认无法联系状态
     */
    private int status;
    /**
     * 描述
     */
    private String desc;
    UnContactStatusEnum(int accountStatus, String desc){
        this.status=accountStatus;
        this.desc=desc;
    }
}
