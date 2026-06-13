package com.drstrong.health.assistant.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author chuangyin
 * @date 2026/1/4 10:08
 * @description
 */
@Data
public class DaShiftStatusRestTimeDTO {
    @ApiModelProperty("调整为休息的次数")
    private Integer restCount;

    @ApiModelProperty("调整原因")
    private String reason;

    @ApiModelProperty("接收工单数")
    private Integer receiveWorkOrderCount;

    @ApiModelProperty("已完成工单数")
    private Integer completeWorkOrderCount;

    @ApiModelProperty("回滚工单数")
    private Integer rollbackWorkOrderCount;

    @ApiModelProperty("休息开始时间")
    private Date restStartTime;

    @ApiModelProperty("休息结束时间")
    private Date restEndTime;
}
