package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EffectiveWorkVO {

    @ApiModelProperty("工单ID")
    private String workOrderId;

    @ApiModelProperty("群聊id")
    private String doctorPatientGroupId;

    @ApiModelProperty("私聊id")
    private String assistantPatientGroupId;
}
