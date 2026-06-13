package com.drstrong.health.cure.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author zth
 * @Date 2025/01/23/17:01
 */
@Data
public class CompleteReserveDetail {
    private String patientName;
    private LocalDate reserveDate;
    private String reserveSn;
    private Long sourceBusinessId;
    private String sourceBusinessType;
    private LocalDateTime createdAt;
    private LocalDate followUpReserveDates;
}
