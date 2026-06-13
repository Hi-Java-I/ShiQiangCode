package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description WorkOrderRuleConfigEntity
 * @since 2024/11/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("workOrder_access_config")
public class WorkOrderRuleConfigEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工单类型
     */
    private Integer businessType;

    /**
     * 触达类型 AccessTypeEnum
     */
    private Integer accessType;

    /**
     * 条件规则
     */
    private String conditionCode;

    /**
     * 触达内容
     */
    private String accessContent;

    /**
     * 触达顺序
     */
    //private Integer accessSort;

    /**
     * 触达时机类型 AccessOpportunityTypeEnum
     */
    private Integer accessOpportunityType;

    /**
     * 使用状态(0 未使用,1-使用)
     */
    private Integer useState;

    /**
     * 触达时机
     */
    private String accessOpportunityValue;

    private Integer version;

    @TableLogic
    private Integer delFlag;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private Long changedBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;
}
