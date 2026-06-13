package com.drstrong.health.im.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @desc 群聊聊天记录查询
 *
 * @author xushaohua
 * @date 2021-8-24
 */
@Data
@Accessors(chain = true)
public class GroupChatRecordDTO {

    /**
     * 群聊id
     */
    @ApiModelProperty(value = "群聊id",required = true)
    private String groupId;

    /**
     * 最后一条消息id
     */
    @ApiModelProperty(value = "最后一条消息id, 不传默认从最新消息开始往上截取",required = false)
    private Long msgId;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间",required = false)
    private Long startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间",required = false)
    private Long endTime;

    /**
     * 当前第几页
     */
    @ApiModelProperty(value = "当前第几页",required = true)
    private Integer page;

    /**
     * 每页条数
     */
    @ApiModelProperty(value = "每页条数",required = true)
    private Integer pageSize;
}
