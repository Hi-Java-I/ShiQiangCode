package com.drstrong.health.imapi.domain.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Map;

@Accessors(chain = true)
@Data
public class ChatRecordDTO implements Serializable {

    private static final long serialVersionUID = -3154472506386477433L;
    /**
     * 消息的 ID
     */
    @ApiModelProperty(value = "消息的 ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long msgId;

    /**
     * 业务消息类型，具体见 MsgTypeEnum 枚举类 code
     */
    @ApiModelProperty(value = "业务消息类型，具体见 MsgTypeEnum 枚举类 code")
    private Integer msgType;

    /**
     * 消息状态 0：正常  -1 撤回
     */
    @ApiModelProperty(value = "消息状态 0：正常  -1 撤回")
    private Integer msgStatus;

    /**
     * chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调
     */
    @ApiModelProperty(value = "chat”单聊回调、“groupchat”群聊回调包含了群组和聊天室的消息回调")
    private String chatType;

    /**
     * 消息的发送方
     */
    @ApiModelProperty(value = "消息的发送方")
    private String from;

    /**
     * 用户姓名
     */
    @ApiModelProperty(value = "消息发送人姓名")
    private String username;

    /**
     * 头像地址
     */
    @ApiModelProperty(value = "消息发送人头像地址")
    private String headUrl;

    /**
     * 消息的接收方 groupId
     */
    @ApiModelProperty(value = "消息的接收方 groupId")
    private String to;

    /**
     * 环信接收到此消息的时间戳
     */
    @ApiModelProperty(value = "环信接收到此消息的时间戳")
    private Long timestamp;

    /**
     * 撤回时间
     */
    @ApiModelProperty(value = "撤回此消息的时间戳")
    private long recallTimestamp;

    /**
     * 自定义扩展属性
     */
    @ApiModelProperty(value = "自定义扩展属性")
    private Map<String, Object> ext;


    @ApiModelProperty(value = "消息体内")
    private Map<String, Object> bodies;


}
