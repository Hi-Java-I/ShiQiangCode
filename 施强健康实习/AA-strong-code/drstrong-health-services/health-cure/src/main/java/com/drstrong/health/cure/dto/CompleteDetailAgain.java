package com.drstrong.health.cure.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author zth
 * @Date 2025/01/26/17:59
 */
@Data
public class CompleteDetailAgain {
    private String patientName;
    private LocalDate reserveDate;
    private String sourceBusinessType;
    private Long sourceBusinessId;
    private LocalDateTime createdAt;
    private Integer businessType;
    private LocalDate followUpReserveDates;
}
