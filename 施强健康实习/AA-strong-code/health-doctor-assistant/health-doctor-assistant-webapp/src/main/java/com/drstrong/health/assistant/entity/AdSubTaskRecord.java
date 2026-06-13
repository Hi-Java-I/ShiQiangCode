package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
@TableName("ad_sub_task_record")
@ApiModel(value = "AdSubTaskRecord对象", description = "子任务表")
public class AdSubTaskRecord implements Serializable {

    private static final long serialVersionUID = 202407021107523523L;

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("待办工单id")
    @TableField("work_order_id")
    private Long workOrderId;

    @ApiModelProperty("父ID")
    @TableField("parent_task_id")
    private Long parentTaskId;

    @ApiModelProperty("业务id（预约单ID、医生用户中心id）")
    @TableField("business_id")
    private String businessId;

    @ApiModelProperty("业务类型 BD_CURE_RESERVE_ORDER，DA_CURE_RESERVE_ORDER复诊预约待办")
    @TableField("business_type")
    private String businessType;

    @ApiModelProperty("0-0（确认知晓、修改复诊日期）")
    @TableField("condition_status")
    private String conditionStatus;

    @ApiModelProperty("0 未完成 1 进行中 2 已完成 3 已失效")
    @TableField("task_status")
    private Integer taskStatus;

    @ApiModelProperty("完成标识 1 自动完成 2 手动完成")
    @TableField("finish_flag")
    private Integer finishFlag;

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
    @TableLogic
    private Boolean delFlag;

    @ApiModelProperty("备注")
    @TableField("remarks")
    private String remarks;

    @ApiModelProperty("扩展信息")
    @TableField("extra")
    private String extra;
}
