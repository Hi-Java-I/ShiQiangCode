package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 活动量表扩张信息实体
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 14:23 2025/3/20
 * @description ：活动量表扩张信息实体
 */
@Data
@TableName("ehp.activity_project_scale_ext")
public class ActivityProjectScaleExtEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long scaleId;

    private String fillJsonSample;

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    private Long createdBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    private Long changedBy;

    private Integer delFlag;
}
