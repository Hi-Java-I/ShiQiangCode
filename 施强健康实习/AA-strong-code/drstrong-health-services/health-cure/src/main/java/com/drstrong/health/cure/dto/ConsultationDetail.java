package com.drstrong.health.cure.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author zth
 * @Date 2025/01/23/17:02
 */
@Data
public class ConsultationDetail {
    private String sourceBusinessType;
    private LocalDateTime createdAt;
    private List<LocalDate> followUpReserveDates;
}
