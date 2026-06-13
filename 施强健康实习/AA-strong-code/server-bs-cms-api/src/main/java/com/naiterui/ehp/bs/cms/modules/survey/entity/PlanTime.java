package com.naiterui.ehp.bs.cms.modules.survey.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;

/**
 * <pre>
 * 计划执行天信息表
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:31
 * @since 1.0.0
 */
@Data
@TableName("dr_plan_time")
public class PlanTime extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 138426074764595767L;

    private Long id;
    private Long planId;
    private Integer day;
}
