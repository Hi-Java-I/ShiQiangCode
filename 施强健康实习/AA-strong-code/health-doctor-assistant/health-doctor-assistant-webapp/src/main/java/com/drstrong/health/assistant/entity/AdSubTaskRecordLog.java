package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 有效工单表
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("ad_sub_task_record_log")
@ApiModel(value = "AdSubTaskRecordLog对象", description = "子任务流程表")
public class AdSubTaskRecordLog implements Serializable {

    private static final long serialVersionUID = 202407021107523523L;

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("子任务id")
    @TableField("task_record_id")
    private Long taskRecordId;

    @ApiModelProperty("0-0（确认知晓、修改复诊日期）")
    @TableField("before_condition_status")
    private String beforeConditionStatus;

    @ApiModelProperty("0-0（确认知晓、修改复诊日期）")
    @TableField("after_condition_status")
    private String afterConditionStatus;

    @ApiModelProperty("操作日志")
    @TableField("operator_content")
    private String operatorContent;

    @ApiModelProperty("创建时间")
    @TableField("created_at")
    private LocalDateTime createdAt;

    @ApiModelProperty("操作人")
    @TableField("operator_id")
    private Long operatorId;

    @ApiModelProperty("操作人类型")
    @TableField("operator_role")
    private Integer operatorRole;

    @ApiModelProperty("创建人")
    @TableField("created_by")
    private Long createdBy;

    @ApiModelProperty("修改时间")
    @TableField("changed_at")
    private LocalDateTime changedAt;

    @ApiModelProperty("修改人")
    @TableField("changed_by")
    private Long changedBy;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    @TableField("del_flag")
    private Boolean delFlag;

    @ApiModelProperty("备注")
    @TableField("remarks")
    private String remarks;
}
