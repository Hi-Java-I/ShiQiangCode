package com.drstrong.health.assistant.model.request.docking.prviatechat.docking.event;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liping
 * @since 2021/12/23
 */
@Data
@ApiModel("私聊事件实体类")
public class ChatEventRequest implements Serializable {
    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医助用户中心id")
    private Long ucAssistantId;

    @ApiModelProperty("bd用户中心id")
    private Long ucBDId;

    @ApiModelProperty("bd erpid")
    private String erpId;

    @ApiModelProperty("绑定bd erpid")
    private String binderpId;

    @ApiModelProperty("绑定bd用户中心id")
    private String bindUcBDId;

    @ApiModelProperty(value = "事件规则id", required = true)
    private String eventId;

    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("备用字段")
    private String alternateField;

    @ApiModelProperty("事件时间")
    private String createdAt;

    @ApiModelProperty("环信消息id")
    private String msgId;

}
