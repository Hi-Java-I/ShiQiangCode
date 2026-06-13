package com.drstrong.health.assistant.model.dto;

import lombok.Data;

@Data
public class DoctorAssistantSumWorkTimeDTO {

    /**
     * 坐班时间总时长
     */
    private Long sumWorkingSeconds;

    private Long ucUserId;

}
