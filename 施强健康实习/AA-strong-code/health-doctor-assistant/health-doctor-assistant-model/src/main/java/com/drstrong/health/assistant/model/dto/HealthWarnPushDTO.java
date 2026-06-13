package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author chuangyin
 * @date 2025/12/19 10:48
 * @description 健管预警推送数据类
 */
@Data
public class HealthWarnPushDTO {
    // ------ 工单类指标 ------
    @ApiModelProperty("处理工单数")
    private Integer processedWorkOrderCount;

    @ApiModelProperty("回滚工单数")
    private Integer rollbackWorkOrderCount;

    @ApiModelProperty("已完成工单数")
    private Integer finishedWorkOrderCount;

    // ------ 呼叫类指标 ------
    @ApiModelProperty("呼出量")
    private Integer outboundCallCount;

    @ApiModelProperty("呼出接通量")
    private Integer outboundConnectedCount;

    @ApiModelProperty("呼出接通率（0-100，百分比）")
    private BigDecimal outboundConnectionRate;

    @ApiModelProperty("呼出通话总时长（单位：秒）")
    private Integer outboundCallDuration;

    @ApiModelProperty("呼出平均通话时长（单位：秒）")
    private BigDecimal outboundAvgCallDuration;

    // ------ 满意度 ------
    @ApiModelProperty("满意度评价总数")
    private Integer satisfactionTotal;

    // ------ 绩效 / 效益类指标 ------
    @ApiModelProperty("效益金额（元）")
    private BigDecimal benefitAmount;

    @ApiModelProperty("优秀案例数")
    private Long excellentCaseCount;
}
