package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhangzhenwu
 * @description
 * @since 2024/12/24
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImMsgAiMqMsg extends BaseMessage {

    @ApiModelProperty("消息id")
    private Long msgId;

    @ApiModelProperty("消息内容")
    private String content;

}
