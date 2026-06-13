package com.drstrong.health.imapi.domain.dto;

import com.drstrong.health.common.enums.UserTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 主要用于调用者发送消息时，明确知道环信群组id的情况
 *
 * to字段说明：to就是环信的群组id或者用户id，非业务上医生或患者的id
 */
@Data
@ApiModel
public class CustomMessageDTO {

    /**
     * 聊天类型，users单聊，chatgroups群聊，chatrooms聊天室
     */
    @ApiModelProperty(value = "聊天类型，users单聊，chatgroups群聊，chatrooms聊天室",required = true)
    @NotNull(message = "聊天类型不能为空")
    private String chatType;
    /**
     * 发送者
     */
    @ApiModelProperty(value = "发送者")
    @NotNull(message = "发送者不能为空")
    private String from;

    /**
     * 发送者类型
     */
    @ApiModelProperty(value = "发送者类型")
    @NotNull(message = "发送者类型不能为空")
    private UserTypeEnum fromType;
    /**
     * 接收者
     */
    @ApiModelProperty(value = "接收者,群组id",required = true)
    @NotNull(message = "接收者不能为空")
    private String to;
    /**
     * 消息类型（业务）
     */
    @ApiModelProperty(value = "消息类型",required = true)
    @NotNull(message = "消息类型不能为空")
    private Integer msgType;
    /**
     * 自定义消息体
     */
    @ApiModelProperty(value = "自定义消息体，key-value",required = true)
    private Map<String, Object> data;

    /**
     * 扩展内容——扩展消息体
     */
    @ApiModelProperty(value = "扩展消息体，key-value",required = true)
    private Map<String, Object> extension;

}
