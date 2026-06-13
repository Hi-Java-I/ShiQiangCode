package com.drstrong.health.common.dto.cure;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 电话问诊计时DTO
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:23 2025/11/11
 * @description ：电话问诊计时DTO
 */
@Data
@Accessors(chain = true)
public class PhoneConsultTimerDTO {

    /**
     * 通话记录id
     */
    private Long cdrId;

    /**
     * tccc会话sessionId
     */
    private String sessionId;

    /**
     * 问诊记录id
     */
    private Long cureConsultId;

    /**
     * 电话接通标志 0-未接通  1-已接通
     */
    private Integer acceptFlag;
}
