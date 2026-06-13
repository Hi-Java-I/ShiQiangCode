package com.naiterui.ehp.bs.patient.domain;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 随访量表问题选项表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dr_survey_option")
public class SurveyOption extends BaseEntity {

	/**
     * 随访量表ID
     */
	@Column(name = "survey_id")
    private Long surveyId;
    /**
     * 随访量表问题ID
     */
	@Column(name = "survey_question_id")
    private Long surveyQuestionId;
    /**
     * 选项排序
     */
	@Column(name = "option_order")
    private Integer optionOrder;
    /**
     * 选项内容
     */
	@Column(name = "option_content")
    private String optionContent;
    /**
     * 选项分值
     */
	@Column(name = "option_score")
    private Integer optionScore;
    
}
