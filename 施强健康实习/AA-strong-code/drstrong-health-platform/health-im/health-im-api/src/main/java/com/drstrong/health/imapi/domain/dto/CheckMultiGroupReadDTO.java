package com.drstrong.health.imapi.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author zth
 * @Date 2025/01/09/10:25
 */
@Data
public class CheckMultiGroupReadDTO {
    private Long ucPatientId;
    private Long ucDoctorId;
    private List<Integer> groupTypeList;
    private LocalDateTime dateTime;
}
