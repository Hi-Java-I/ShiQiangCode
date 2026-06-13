package com.drstrong.health.imapi.domain.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class EffectiveSimpleChatRecord implements Serializable {

    @ApiModelProperty(value = "沟通类型 0-群组  1-虚拟电话")
    private Integer communicationType = 0;

    @ApiModelProperty(value = "群组ID")
    private String groupId;

    @ApiModelProperty(value = "消息ID")
    private Long msgId;

    @ApiModelProperty(value = "消息类型")
    private Integer msgType;

    @ApiModelProperty(value = "发送人")
    private String from;

    @ApiModelProperty(value = "时间戳")
    private Long timestamp;


}
