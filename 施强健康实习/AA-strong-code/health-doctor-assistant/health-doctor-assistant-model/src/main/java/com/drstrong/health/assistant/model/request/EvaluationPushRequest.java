package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("系统推送满意度卡片")
public class EvaluationPushRequest {

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

}
