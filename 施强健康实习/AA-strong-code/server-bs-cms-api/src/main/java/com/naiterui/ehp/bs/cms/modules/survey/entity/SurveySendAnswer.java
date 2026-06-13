package com.naiterui.ehp.bs.cms.modules.survey.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 随访量表推送答案表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_survey_send_answer")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveySendAnswer extends BaseEntity {
    private static final long serialVersionUID = 6199055721604964351L;

    /**
     * 随访量表推送记录ID
     */
    private Long surveySendId;
    /**
     * 随访量表ID
     */
    private Long surveyId;
	/**
     * 随访量表问题ID
     */
    private Long surveyQuestionId;
    /**
     * 答案排序
     */
    private Integer answerOrder;
    /**
     * 答案详情
     */
    private String answerDetail;
    /**
     * 答案得分
     */
    private Integer answerScore;
    
}
