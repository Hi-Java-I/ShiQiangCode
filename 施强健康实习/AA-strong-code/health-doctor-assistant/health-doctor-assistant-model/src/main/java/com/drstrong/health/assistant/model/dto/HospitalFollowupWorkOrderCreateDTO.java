package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author: xck
 * @Date: 2025/06/24 16:53
 */
@Data
public class HospitalFollowupWorkOrderCreateDTO {
    private String param;

    private List<Long> ucPatientIds;
}
