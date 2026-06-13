package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2022/10/10
 * 私聊工单事件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrivateChatWorkOrderMqMsg extends BaseMessage {

    @ApiModelProperty("环信消息id")
    private Long msgId;

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("发送者类型：0-患者，1-医生，6-销售，7-健管")
    private Integer userType;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("销售/健管用户中心id")
    private Long ucUserId;

    @ApiModelProperty("发送MQ时redis key设置的值")
    private String privateChatMsgTimeValue;

    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("消息类型")
    private Integer msgType;

    @ApiModelProperty("消息内容")
    private String msgContent;

    @ApiModelProperty("消息url")
    private String msgUrl;

    @ApiModelProperty("健管工单所属人")
    private Long belongUserId;

    @ApiModelProperty("小结id")
    private String chatSummaryId;

    @Override
    public String getSerialNumber() {
        return msgId != null?this.msgId.toString():this.chatSummaryId;
    }

}
