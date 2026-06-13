package com.drstrong.health.common.enums;

/**
 * rocketMq延迟级别枚举
 * @author zhangzhenwu
 *
 * 华为云rocketmq配置延时等级
 * 1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 10m 20m 30m 1h 23h 24h 30d
 */
public enum MqDelayLevelEnum {

    _1_SECOND(1, "1s"),
    _5_SECOND(2, "5s"),
    _10_SECOND(3, "10s"),
    _30_SECOND(4, "30s"),
    _1_MINUTE(5, "1m"),
    _5_MINUTE(9, "5m"),
    _10_MINUTE(12, "10m"),
    _20_MINUTE(13, "20m"),
    _30_MINUTE(14, "30m"),
    _1_HOUR(15, "1h"),
    _23_HOUR(16, "23h"),
    _24_HOUR(17, "24h"),
    _30_DAY(18, "30d");

    private final Integer delayLevel;
    private final String time;

    MqDelayLevelEnum(Integer delayLevel, String time) {
        this.delayLevel = delayLevel;
        this.time = time;
    }
    public Integer getDelayLevel() { return delayLevel; }
    public String getTime() { return time; }
}
