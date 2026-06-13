package com.drstrong.health.assistant.bo;

import lombok.Data;

import java.time.LocalTime;

/**
 * @Author: zsy
 * @Date: 2024/10/9 13:38
 */
@Data
public class SmsRestrictionsBO {
    /**
     * 开始时间
     */
    private LocalTime startTime;
    /**
     * 结束时间
     */
    private LocalTime endTime;
    /**
     * 最大发送次数
     */
    private Integer maximum;
    /**
     * 角色
     */
    private Integer role;
}
