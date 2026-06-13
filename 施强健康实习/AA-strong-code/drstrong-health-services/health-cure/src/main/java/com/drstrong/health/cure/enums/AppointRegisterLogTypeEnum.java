package com.drstrong.health.cure.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author wuheng
 * 预约挂号日志类型
 */
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum AppointRegisterLogTypeEnum {

    APPOINT_REGISTER("预约挂号"),
    CANCEL_APPOINT_REGISTER("取消预约挂号"),
    TIMED_TASK_SYNCHRONIZATION("定时任务同步状态"),
    ;

    private String desc;

}
