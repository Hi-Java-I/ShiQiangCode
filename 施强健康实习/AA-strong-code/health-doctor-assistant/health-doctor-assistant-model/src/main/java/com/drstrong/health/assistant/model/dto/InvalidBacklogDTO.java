package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/11/29 11:30
 */
@Data
public class InvalidBacklogDTO {
    private String param;

    private List<Long> ucDoctorIds;
}
