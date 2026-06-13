package com.drstrong.health.common.request.im;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("IM消息已读Request")
public class QueryImMsgRequest {

    @ApiModelProperty("医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("群聊类型")
    private Integer groupType;

    @ApiModelProperty("消息类型")
    private Integer msgType;

    @ApiModelProperty("消息内容")
    private String msgContent;

    @ApiModelProperty("消息开始时间")
    private Long startTime;

    @ApiModelProperty("消息结束时间")
    private Long endTime;

    @ApiModelProperty("群聊Id")
    private String groupId;

    @ApiModelProperty("消息发送人")
    private String from;

    @ApiModelProperty("消息id")
    private Long msgId;

    @ApiModelProperty("消息状态")
    private Integer msgStatus;

    @ApiModelProperty(value = "当前第几页")
    private Integer page = 1;

    @ApiModelProperty(value = "每页条数")
    private Integer pageSize = 10;
}
