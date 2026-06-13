package com.naiterui.ehp.bs.cms.modules.survey.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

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
@TableName("dr_survey_send_report")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveySendReport extends BaseEntity {
    private static final long serialVersionUID = 6199055721604964351L;

    /**
     * 随访量表ID
     */
    private Long surveyId;
	/**
     * 已发送记录数
     */
    private Integer sendCount;
    /**
     * 已提交记录数
     */
    private Integer submitCount;
    /**
     * 已指导记录数
     */
    private Integer guideCount;
    
}
