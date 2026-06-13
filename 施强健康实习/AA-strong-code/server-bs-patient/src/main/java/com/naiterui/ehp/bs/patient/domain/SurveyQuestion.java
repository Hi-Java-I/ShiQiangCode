package com.naiterui.ehp.bs.patient.domain;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 随访量表问题表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dr_survey_question")
public class SurveyQuestion extends BaseEntity {
	/**
	 * 问题类型：单选
	 */
	public static final Integer TYPE_SINGLE_CHOICE = 0;
	/**
	 * 问题类型：多选
	 */
	public static final Integer TYPE_MULTIPLE_CHOICE = 1;
	/**
	 * 问题类型：文本
	 */
	public static final Integer TYPE_TEXT = 2;
	/**
	 * 问题类型：自动计算得分
	 */
	public static final Integer TYPE_AUTO_SCORE = 3;

	/**
	 * 前端定制化计算规则得分
	 */
	public static final Integer TYPE_CUSTOM_SCORE = 99;
	
	/**
     * 随访量表ID
     */
	@Column(name = "survey_id")
    private Long surveyId;
    /**
     * 问题
     */
	@Column(name = "question_name")
    private String questionName;
    /**
     * 问题类型: 0单选，1多选，2填空，3自动计算得分
     */
	@Column(name = "question_type")
    private Integer questionType;
    /**
     * 自动计算得分开始位置
     */
	@Column(name = "auto_score_start")
    private Integer autoScoreStart;
    /**
     * 自动计算得分结束位置
     */
	@Column(name = "auto_score_end")
    private Integer autoScoreEnd;
    
}
