package com.naiterui.ehp.bs.patient.domain;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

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
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dr_survey_send_answer")
public class SurveySendAnswer extends BaseEntity {
	/**
     * 随访量表推送记录ID
     */
	@Column(name = "survey_send_id")
    private Long surveySendId;
    /**
     * 随访量表ID
     */
	@Column(name = "survey_id")
    private Long surveyId;
	/**
     * 随访量表ID
     */
	@Column(name = "survey_question_id")
    private Long surveyQuestionId;
    /**
     * 答案排序
     */
	@Column(name = "answer_order")
    private Integer answerOrder;
    /**
     * 答案详情
     */
	@Column(name = "answer_detail")
    private String answerDetail;
    /**
     * 答案得分
     */
	@Column(name = "answer_score")
    private Integer answerScore;

}
