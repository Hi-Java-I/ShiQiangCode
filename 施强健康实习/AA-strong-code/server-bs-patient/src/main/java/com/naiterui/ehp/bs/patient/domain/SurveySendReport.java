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
 * 随访量表推送统计表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dr_survey_send_report")
public class SurveySendReport extends BaseEntity {
	
	/**
     * 随访量表ID
     */
	@Column(name = "survey_id")
    private Long surveyId;
	/**
     * 已发送记录数
     */
	@Column(name = "send_count")
    private Integer sendCount;
    /**
     * 已提交记录数
     */
	@Column(name = "submit_count")
    private Integer submitCount;
    /**
     * 已指导记录数
     */
	@Column(name = "guide_count")
    private Integer guideCount;

}
