package com.drstrong.health.message.mq.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum SystemAlarmTypeEnum {
    CRON_JOB(90001, "定时任务报警"),

    ORDERSEND_JOB(90002, "订单推送异常报警"),

    WHOLE_PROCESS(80001, "全病程报警"),

    NOTICE_JOB(90003, "通知推送异常报警"),
    //建管推送预警
    CONSTRUCTION_ALERT(70001, "建管推送预警"),

    TEXT_MESSAGE(90004, "系统告警（文本消息）");



    private final Integer value;
    private final String description;

    SystemAlarmTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static boolean isCronJob(String value) {
        return String.valueOf(CRON_JOB.value).equalsIgnoreCase(value);
    }

    public static SystemAlarmTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
