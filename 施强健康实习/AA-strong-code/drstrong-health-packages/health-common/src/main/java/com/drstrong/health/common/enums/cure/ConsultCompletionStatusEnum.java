package com.drstrong.health.common.enums.cure;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 问诊完成状态枚举
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:53 2025/11/21
 * @description ：问诊完成状态枚举
 */
@Getter
@AllArgsConstructor
public enum ConsultCompletionStatusEnum {

    /**
     * 默认状态
     */
    DEFAULT(0, "默认状态"),
    
    /**
     * 协助医生确认时间
     */
    CONFIRM_DOCTOR_TIME(1, "协助医生确认时间"),
    
    /**
     * 确认医生已知晓
     */
    DOCTOR_ACKNOWLEDGED(2, "确认医生已知晓"),
    
    /**
     * 无法触达医生
     */
    UNABLE_TO_REACH_DOCTOR(3, "无法触达医生");

    private Integer code;
    private String description;

}
