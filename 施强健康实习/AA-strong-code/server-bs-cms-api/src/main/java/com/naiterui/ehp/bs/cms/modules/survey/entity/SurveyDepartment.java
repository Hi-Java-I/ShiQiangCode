package com.naiterui.ehp.bs.cms.modules.survey.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <pre>
 * 问卷科室关联关系表
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:27
 * @since 1.0.0
 */
@Data
@TableName("dr_survey_department")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyDepartment extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 9154044870912114870L;

    private Long id;
    private Long surveyId;
    private Integer departmentId;
}
