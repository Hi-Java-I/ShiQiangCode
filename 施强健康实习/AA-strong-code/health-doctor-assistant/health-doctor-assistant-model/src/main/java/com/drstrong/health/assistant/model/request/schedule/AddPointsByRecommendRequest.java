package com.drstrong.health.assistant.model.request.schedule;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AddPointsByRecommendRequest {

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime addDate;

    @ApiModelProperty
    private Long ucDoctorAssistantId;
}
