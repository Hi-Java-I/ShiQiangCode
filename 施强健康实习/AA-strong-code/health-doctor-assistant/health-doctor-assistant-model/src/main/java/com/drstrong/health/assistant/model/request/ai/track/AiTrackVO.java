package com.drstrong.health.assistant.model.request.ai.track;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AiTrackVO {

    @ApiModelProperty("时间")
    private String time;

    @ApiModelProperty("内容")
    private String title;
}
