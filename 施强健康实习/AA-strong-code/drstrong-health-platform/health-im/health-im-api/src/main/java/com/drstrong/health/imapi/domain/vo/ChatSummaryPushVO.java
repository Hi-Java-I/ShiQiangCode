package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class ChatSummaryPushVO {

    @NotBlank(message = "chatSummaryId not blank")
    private String chatSummaryId;

    @ApiModelProperty("医生助手姓名")
    private String doctorAssistantName;

    @ApiModelProperty("三方群聊ID")
    private String doctorPatientGroupId;

    @ApiModelProperty("工单ID")
    private Long workOrderId;
}
