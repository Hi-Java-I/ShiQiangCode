package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 退出临观组
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class ExpiredExitGroupMqMsg extends BaseMessage {

    @ApiModelProperty("活动模板id")
    private Long activityTemplateId;

    @ApiModelProperty("修改状态")
    private Integer groupStatus;

    @ApiModelProperty("操作人")
    private Long operUcUserId;

}
