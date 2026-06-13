package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreWaitBuyAiAgentServiceMqMsg extends BaseMessage {

    @ApiModelProperty("父处方编号")
    private String parentSn;

    @ApiModelProperty("处方发送时间")
    private Date prePushTime;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("服务轮次")
    private Integer serviceRounds;

    @ApiModelProperty("次数")
    private Integer times;

    @ApiModelProperty("主动触达消息id")
    private List<String> activeServiceMsgIds;

    @ApiModelProperty("检查患者是否已读主动触达消息")
    private Boolean checkPatientReadMsg;

    @ApiModelProperty("医助回复中断智能体")
    private Boolean assistantReplyInterrupt;

    @ApiModelProperty("是否主动触达过")
    private Boolean proactivelyReachingOut;

    @ApiModelProperty("患者私聊群id")
    private String patientPrivateGroupId;

    @ApiModelProperty("是否终止智能体服务")
    private Boolean terminatesAiAgent;

    @ApiModelProperty("智能体场景码")
    private String sceneCode;

    @ApiModelProperty("预约单id")
    private Long cureReserveId;



    @ApiModelProperty("是否购买场景，仅为未注册智能体使用")
    private Boolean unConfirmDateBuy;
    @ApiModelProperty("购买场景未确认延迟时间，仅为未注册智能体使用")
    private Long unConfirmDateDelaySeconds;
}
