package com.drstrong.health.common.mq;

import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.mq.support.IMqMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 私聊回复事件实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRecordMqMsg extends BaseMessage {


    @ApiModelProperty("环信消息id")
    private Long msgId;
    @ApiModelProperty("工单id")
    private Long workOrderId;
    @ApiModelProperty("发送者类型 ,0患者，1医生，6医助,7医生助手")
    private Integer userType;
    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;
    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;
    @ApiModelProperty("医助用户中心id")
    private Long ucAssistantId;
    @ApiModelProperty("bd erpid")
    private String assistantErpId;
    @ApiModelProperty("bd用户中心id")
    private Long ucBDId;
    @ApiModelProperty("bd erpid")
    private String erpId;
    @ApiModelProperty("绑定bd erpid")
    private String binderpId;
    @ApiModelProperty("绑定bd用户中心id")
    private String bindUcBDId;
    @ApiModelProperty(
            value = "事件规则id",
            required = true
    )
    private String eventId;
    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;
    @ApiModelProperty("事件时间")
    private String createdAt;
    @Override
    public String getSerialNumber() {
        return this.msgId.toString();
    }
}
