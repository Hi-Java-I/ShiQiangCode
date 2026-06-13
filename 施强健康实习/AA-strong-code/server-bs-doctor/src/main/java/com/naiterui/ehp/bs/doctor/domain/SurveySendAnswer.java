package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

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
@TableName("dr_survey_send_answer")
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
     * 随访量表问题ID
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

    /**
     * 备注
     */
    private String remark;

}
