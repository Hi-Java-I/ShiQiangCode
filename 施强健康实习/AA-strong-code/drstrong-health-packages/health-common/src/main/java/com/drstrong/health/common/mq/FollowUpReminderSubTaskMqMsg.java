package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 复诊提醒bd工单过程枚举
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowUpReminderSubTaskMqMsg extends BaseMessage {


    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("业务类型")
    private String subTaskBusinessType;

    @ApiModelProperty("操作枚举 0 已知晓 1修改复诊日期")
    private Integer operatorEnum;

    @ApiModelProperty("操作人ucUserId")
    private Long operatorUcUserId;

    @ApiModelProperty("操作人名字")
    private String operatorName;

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("业务json数据")
    private String subTaskBusinessData;

    @ApiModelProperty("状态枚举，专门为工单适配")
    private Integer taskStatus;

    @Override
    public String getSerialNumber() {
        return this.workOrderId + "";
    }
}
