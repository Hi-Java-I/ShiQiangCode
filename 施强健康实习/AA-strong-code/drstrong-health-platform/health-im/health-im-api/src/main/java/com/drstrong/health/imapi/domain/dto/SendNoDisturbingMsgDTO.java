package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description DelaySendMsgVO
 * @since 2024/7/9
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("延迟消息发送请求体")
public class SendNoDisturbingMsgDTO implements Serializable {

    private static final long serialVersionUID = -8849109045621388160L;

    @ApiModelProperty("群聊ID")
    private String groupId;

    @ApiModelProperty("消息体")
    private String msg;

    /**
     * 下面两个参数为延迟消息的设置:可为空表示无延迟
     * 若 noDisturbingStartTime = 22 , noDisturbingEndTime = 8 则表示当前时间若大于22，则消息延迟到第二条8点开始发送
     */
    @ApiModelProperty("免打扰开始时间")
    private Integer noDisturbingStartTime;

    @ApiModelProperty("免打扰结束时间")
    private Integer noDisturbingEndTime;

    /**
     * 下面两个参数用于设置回调信息:callBackUrl可为空表示消息发送后无后续回调
     * 即发送消息成功后需要执行的后续业务逻辑 回调接口的参数固定为(String businessJSON, String msgId)
     */
    @ApiModelProperty("回调URL")
    private String callBackUrl;

    @ApiModelProperty("业务参数,回调携带")
    private String businessJSON;
}
