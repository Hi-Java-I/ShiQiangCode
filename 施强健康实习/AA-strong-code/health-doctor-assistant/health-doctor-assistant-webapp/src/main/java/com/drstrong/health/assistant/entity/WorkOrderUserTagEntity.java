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
 * @description WorkOrderUserTagEntity
 * @since 2024/11/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("workOrder_user_tag")
public class WorkOrderUserTagEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final Integer OLD_PATIENT = 1;

    @ApiModelProperty("主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工单类型
     */
    private Integer businessType;

    /**
     * 用户ID
     */
    private Long ucUserId;

    /**
     * 触达类型
     */
    private Integer accessType;

    private String bussinessId;

    private Integer tag;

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
