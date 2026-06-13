package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * @author: zkp
 * @date: 2021/9/6
 */

@Data
@TableName("dr_survey_option")
public class SurveyOptionEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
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

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    private String createdBy;

    private String changedBy;

    @TableField(fill = FieldFill.INSERT)
    private Date changedAt;
}
