package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description ImMsgDelaySendMqMsg
 * @since 2024/7/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImMsgDelaySendMqMsg extends BaseMessage {

    @ApiModelProperty("群聊ID")
    private String groupId;

    @ApiModelProperty("消息体")
    private String msg;

    @ApiModelProperty("回调URL")
    private String callBackUrl;

    @ApiModelProperty("业务参数,回调携带")
    private String businessJSON;

}
