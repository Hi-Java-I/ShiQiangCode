package com.drstrong.health.common.request.im;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @Author zhangzhenwu
 * @Create 2025/08/09
 * @ClassName: ImMsgReadRequest
 * @Description : IM消息已读Request
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("IM消息已读Request")
public class ImMsgReadRequest {

    @ApiModelProperty("消息开始时间")
    private Long startTime;

    @ApiModelProperty("消息结束时间")
    private Long endTime;

    @ApiModelProperty("群聊Id")
    private String groupId;

    @ApiModelProperty("消息发送人")
    private String from;

    @ApiModelProperty("消息已读人")
    private String readPerson;

    @ApiModelProperty("消息类型")
    private Integer msgType;

    @ApiModelProperty("消息体")
    private Map<String, Object> msgBody;

    @ApiModelProperty("消息id")
    private Long msgId;
}
