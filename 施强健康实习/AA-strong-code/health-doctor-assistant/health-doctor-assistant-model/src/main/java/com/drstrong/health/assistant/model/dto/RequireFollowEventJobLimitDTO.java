package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.util.List;

/**
 * @ClassName NewFollowupReminderTomorrowDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/25 14:00
 */
@Data
public class RequireFollowEventJobLimitDTO {
    private String param;

    private List<Long> ucPatientIds;
}
