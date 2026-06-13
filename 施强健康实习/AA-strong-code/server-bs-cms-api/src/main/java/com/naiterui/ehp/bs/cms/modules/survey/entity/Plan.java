package com.naiterui.ehp.bs.cms.modules.survey.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;

/**
 * <pre>
 * 随访计划表
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:30
 * @since 1.0.0
 */
@Data
@TableName("dr_plan")
public class Plan extends BaseEntity implements Serializable {
    private static final long serialVersionUID = -556119074738156041L;

    private Long id;
    private String name;
    private Long surveyId;
    private Integer type;
    private String remark;
    private Boolean available;
    private Long doctorId;
}
