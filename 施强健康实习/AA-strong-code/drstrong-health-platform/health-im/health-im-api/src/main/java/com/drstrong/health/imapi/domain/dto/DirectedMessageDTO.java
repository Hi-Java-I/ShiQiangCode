package com.drstrong.health.imapi.domain.dto;

import com.drstrong.health.common.enums.UserTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Map;

/**
 * @Author: zsy
 * @Date: 2024/11/20 16:33
 */
@Data
@ApiModel
public class DirectedMessageDTO {
    /**
     * 发送者环信id，优先级高于 ucUserId
     */
    @ApiModelProperty(value = "发送者环信id，优先级高于 ucUserId")
    private String from;
    /**
     * 发送者
     */
    @ApiModelProperty(value = "发送者")
    private Long ucUserId;

    /**
     * 发送者类型
     */
    @ApiModelProperty(value = "发送者类型")
    private UserTypeEnum fromType;
    /**
     * 接收者
     */
    @ApiModelProperty(value = "接收者,群组id", required = true)
    @NotNull(message = "接收者不能为空")
    private String to;
    /**
     * 消息类型（业务）
     */
    @ApiModelProperty(value = "消息类型", required = true)
    @NotNull(message = "消息类型不能为空")
    private Integer msgType;
    /**
     * 自定义消息体
     */
    @ApiModelProperty(value = "自定义消息体，key-value", required = true)
    private Map<String, Object> data;

    /**
     * 在群聊内可接受到消息的用户
     */
    @ApiModelProperty(value = "在群聊内可接受到消息的用户", required = true)
    @Size(min = 1, message = "接收用户不能为空")
    private List<String> users;
    /**
     * 在群聊内可以看到消息但不提醒的用户
     */
    @ApiModelProperty(value = "在群聊内可以看到消息但不提醒的用户", required = true)
    private List<String> fakeDirectUsers;

    /**
     * 文本消息内容
     */
    @ApiModelProperty(value = "文本消息内容,普通文本消息需要传参", required = false)
    private String msg;

    /**
     * 各端是否可见
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    @ApiModelProperty(value = "各端是否可见", required = false)
    private List<Integer> imVisibleSetting;

    /**
     * 各端红点是否可见
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    @ApiModelProperty(value = "各端红点是否可见", required = false)
    private List<Integer> imRedDotReminderSetting;
}