package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/11/9 16:53
 */
@Data
public class FollowupFeedbackPlanSendDTO {
    private String param;

    private List<Long> ucDoctorIds;
}
