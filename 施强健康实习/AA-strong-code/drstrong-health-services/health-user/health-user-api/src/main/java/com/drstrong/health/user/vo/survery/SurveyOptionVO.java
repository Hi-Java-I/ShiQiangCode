package com.drstrong.health.user.vo.survery;

import lombok.Data;

import java.util.Date;

/**
 * @author: zkp
 * @date: 2021/9/6
 */

@Data
public class SurveyOptionVO {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    private Date createdAt;

    private String createdBy;

    private String changedBy;

    private Date changedAt;
}
