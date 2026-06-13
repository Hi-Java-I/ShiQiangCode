package com.drstrong.health.im.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/7/6
 */
@Data
public class PartGroupChatDTO {

    /**
     * 群聊id
     */
    @ApiModelProperty(value = "群聊id", required = true)
    private String groupId;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间", required = true)
    private Long startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间", required = true)
    private Long endTime;

}
