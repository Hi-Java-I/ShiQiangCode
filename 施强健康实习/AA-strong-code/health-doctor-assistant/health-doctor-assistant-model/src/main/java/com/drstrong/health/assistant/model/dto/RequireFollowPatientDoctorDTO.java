package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @ClassName NewFollowupReminderTomorrowDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/25 14:00
 */
@Data
public class RequireFollowPatientDoctorDTO {
    @ApiModelProperty(value = "医生id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者id")
    private Long ucPatientId;
}
