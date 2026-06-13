package com.drstrong.health.cure.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * @Author zth
 * @Date 2025/01/26/17:58
 */
@Data
public class UnCompleteDetail {
    private String patientName;
    private LocalDate reserveDate;
    private Integer businessType;
    private String conditionStatus;
    private Integer operatorId;
}
