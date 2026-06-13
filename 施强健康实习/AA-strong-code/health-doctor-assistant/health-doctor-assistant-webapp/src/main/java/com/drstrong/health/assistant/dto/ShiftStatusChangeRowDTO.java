package com.drstrong.health.assistant.dto;

import lombok.Data;

import java.util.Date;

/**
 * @author chuangyin
 * @date 2026/1/5 15:08
 * @description
 */
@Data
public class ShiftStatusChangeRowDTO {
    private Long ucUserId;
    private Integer originalShiftStatus;
    private Integer currentShiftStatus;
    private Date createdAt;
    private String switchReason;
    private Integer switchShiftType;
}
