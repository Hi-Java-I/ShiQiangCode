package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 检查单 临观信息相关表
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("checklist_clinical_detail")
public class ChecklistClinicalDetail extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 检查单主表Id
     */
    private Long checklistId;

    /**
     * 活动id
     */
    private Long activityId;

    /**
     * 活动名称
     */
    private String activityName;

    /**
     * 活动类型 1线上 2线下
     */
    private Integer activityType;

    /**
     * 随访计划id
     */
    private Long daPlanId;

}
