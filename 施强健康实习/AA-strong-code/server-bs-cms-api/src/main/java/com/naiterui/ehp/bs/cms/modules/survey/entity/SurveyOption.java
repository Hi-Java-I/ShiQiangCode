package com.naiterui.ehp.bs.cms.modules.survey.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 随访量表选项表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_survey_option")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyOption extends BaseEntity {
    private static final long serialVersionUID = 6199055721604964351L;

    /**
     * 随访量表ID
     */
    private Long surveyId;
    /**
     * 随访量表问题ID
     */
    private Long surveyQuestionId;
    /**
     * 选项排序
     */
    private Integer optionOrder;
    /**
     * 选项内容
     */
    private String optionContent;
    /**
     * 选项分值
     */
    private Integer optionScore;
    
}
