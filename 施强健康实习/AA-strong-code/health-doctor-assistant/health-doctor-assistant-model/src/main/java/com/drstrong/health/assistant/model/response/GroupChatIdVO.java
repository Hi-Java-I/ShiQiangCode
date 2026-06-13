package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GroupChatIdVO extends OperateWorkOrderReturnVO {

    @ApiModelProperty("群聊id")
    private String groupId;

    @ApiModelProperty("私聊群id")
    private String privateGroupId;

    @ApiModelProperty("导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty("医生私聊群id")
    private String doctorDaGroupId;

}
