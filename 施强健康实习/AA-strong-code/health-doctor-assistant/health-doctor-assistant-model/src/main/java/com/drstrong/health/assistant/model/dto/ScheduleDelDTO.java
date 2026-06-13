package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@Builder
public class ScheduleDelDTO {

    @ApiModelProperty("日程id")
    @NotNull(message = "日程id不能为空")
    private Long id;

    @ApiModelProperty("用户id")
    private Long ucUserId;
}
