package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description MedicalGuideCommunicationReq
 * @since 2024/11/27
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("导诊群患者沟通VO对象")
public class MedicalGuideCommunicationVO implements Serializable {

    @ApiModelProperty("AI是否已生成导诊记录")
    @Builder.Default
    private Boolean createGuideResultFlag = Boolean.FALSE;

    @ApiModelProperty("是否使用AI")
    @Builder.Default
    private Boolean useAIFlag = Boolean.FALSE;

    @ApiModelProperty("AI发送的消息ID")
    private String aiReplayMsgId;

    @ApiModelProperty("是否展示人工服务按钮")
    @Builder.Default
    private Boolean showmanualServiceButton = Boolean.FALSE;

}
