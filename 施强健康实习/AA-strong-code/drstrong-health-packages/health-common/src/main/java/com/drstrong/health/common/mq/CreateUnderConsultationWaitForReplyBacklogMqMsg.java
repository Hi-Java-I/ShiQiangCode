package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description CreateUnderConsultationWaitForReplyBacklogMqMsg
 * @since 2025/5/12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateUnderConsultationWaitForReplyBacklogMqMsg extends BaseMessage {

    @ApiModelProperty("消息ID")
    private Long msgId;

    @ApiModelProperty("患者UCID")
    private Long patientUcId;

    @ApiModelProperty("患者UCID")
    private Long doctorUcId;

    @ApiModelProperty("三方群聊ID")
    private Long groupId;

}
