package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import java.io.Serializable;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 问卷实际推送答案表
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */

@Builder
@Data
@TableName("dr_survey_send_answer")
public class SurveySendAnswerEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 随访问卷推送记录ID
     */
    private Long surveySendId;

    /**
     * 随访问卷总表 dr_survey ID
     */
    private Long surveyId;

    /**
     * 随访问卷问题表 dr_survey_question ID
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

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 修改时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime changedAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 锁
     */
    private Integer version;


}
