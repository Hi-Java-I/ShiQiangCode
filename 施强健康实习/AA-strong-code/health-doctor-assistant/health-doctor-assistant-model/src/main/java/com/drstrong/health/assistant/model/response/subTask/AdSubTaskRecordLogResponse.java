package com.drstrong.health.assistant.model.response.subTask;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author Zan
 * @Create 2024/11/28 17:45
 * @ClassName: AdSubTaskRecordLogResponse
 * @Description : 子任务流程表Response
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AdSubTaskRecordLogResponse对象", description = "子任务流程表")
public class AdSubTaskRecordLogResponse {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("子任务id")
    private Long taskRecordId;

    @ApiModelProperty("0-0（确认知晓、修改复诊日期）")
    private String beforeConditionStatus;

    @ApiModelProperty("0-0（确认知晓、修改复诊日期）")
    private String afterConditionStatus;

    @ApiModelProperty("操作日志")
    private String operatorContent;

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
}

