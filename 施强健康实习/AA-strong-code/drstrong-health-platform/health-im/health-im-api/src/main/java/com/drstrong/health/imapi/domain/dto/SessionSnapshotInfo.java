package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @description: 会话快照
 * @author: xushaohua
 * @date: 2021-11-8
 */
@Accessors(chain = true)
@Data
public class SessionSnapshotInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 群组id
     */
    @ApiModelProperty(value = "群组id",required = true)
    @NotEmpty(message = "群组id不能为空")
    private String groupId;

    /**
     * 最新一条消息记录
     */
    @ApiModelProperty(value = "最新一条消息记录 简洁 展示",required = true)
    private String simpleLatestChatRecord = StringUtils.EMPTY;

    /**
     * 最后
     */
    @ApiModelProperty(value = "未读数",required = true)
    @NotNull(message = "未读数不能为空")
    private Integer unreadNum;

    /**
     * 最新消息时间戳
     */
    @ApiModelProperty(value = "最新消息时间戳",required = true)
    private Long latestMessageTimestamp;
}
