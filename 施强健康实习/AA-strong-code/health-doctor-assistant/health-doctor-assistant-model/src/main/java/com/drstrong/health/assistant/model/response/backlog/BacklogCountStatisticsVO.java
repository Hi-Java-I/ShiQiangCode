package com.drstrong.health.assistant.model.response.backlog;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lx
 * @date 2022/8/12 9:41
 */
@Data
@ApiModel("待办个数统计VO")
public class BacklogCountStatisticsVO {

    @ApiModelProperty("待办过期个数")
    private Integer expireCnt;

    @ApiModelProperty("待处理个数")
    private Integer pendingCnt;

    @ApiModelProperty("明日复诊未读个数")
    private Integer reserveUnReadCnt;
}
