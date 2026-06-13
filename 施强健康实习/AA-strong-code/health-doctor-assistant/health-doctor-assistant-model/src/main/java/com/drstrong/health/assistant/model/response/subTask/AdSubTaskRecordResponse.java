package com.drstrong.health.assistant.model.response.subTask;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/9
 */
@Data
public class AdSubTaskRecordResponse {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("待办工单id")
    private Long workOrderId;

    @ApiModelProperty("父ID")
    private Long parentTaskId;

    @ApiModelProperty("业务id（预约单ID、医生用户中心id）")
    private String businessId;

    @ApiModelProperty("业务类型 BD_CURE_RESERVE_ORDERDA_CURE_RESERVE_ORDER复诊预约待办")
    private String businessType;

    @ApiModelProperty("0-0（确认知晓、修改复诊日期）")
    private String conditionStatus;

    @ApiModelProperty("0 未完成 1 进行中 2 已完成")
    private Integer taskStatus;

    @ApiModelProperty("完成标识 1 自动完成 2 手动完成")
    private Integer finishFlag;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("操作人")
    private Long operatorId;

    @ApiModelProperty("操作人类型")
    private Integer operatorRole;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    private LocalDateTime changedAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    private Boolean delFlag;

    @ApiModelProperty("备注")
    private String remarks;
    @ApiModelProperty("判断是否为BD工单")
    private Boolean bdWork;
    @ApiModelProperty("判断能否操作BD工单")
    private Boolean operateWork;
}
