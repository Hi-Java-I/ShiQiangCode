package com.naiterui.ehp.bs.cms.modules.survey.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 随访量表问题表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_survey_question")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyQuestion extends BaseEntity {
    private static final long serialVersionUID = 6199055721604964351L;

    /**
     * 随访量表ID
     */
    private Long surveyId;
    /**
     * 问题
     */
    private String questionName;
    /**
     * 问题类型: 0单选，1多选，2填空，3自动计算得分
     */
    private Integer questionType;
    /**
     * 自动计算得分开始位置
     */
    private Integer autoScoreStart;
    /**
     * 自动计算得分结束位置
     */
    private Integer autoScoreEnd;
    
}
