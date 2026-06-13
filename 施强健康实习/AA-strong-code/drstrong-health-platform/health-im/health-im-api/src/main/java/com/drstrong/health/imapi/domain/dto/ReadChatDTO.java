package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzhenwu
 */
@Accessors(chain = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReadChatDTO implements Serializable {

    @ApiModelProperty(value = "消息id")
    private Long msgId;

    @ApiModelProperty(value = "消息发送人")
    private String from;

    @ApiModelProperty(value = "回执接收人")
    private String msgRecipient;

    @ApiModelProperty(value = "消息id列表")
    private List<String> msgIds;

    @ApiModelProperty(value = "群组ID")
    private String groupId;

}
