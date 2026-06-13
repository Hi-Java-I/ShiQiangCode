package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author: zkp
 * @date: 2021/9/6
 */
@Data
@TableName("dr_survey_question")
public class SurveyQuestionEntity implements Serializable {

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
     * 问题类型：总分/1.25 标准分
     */
    public static final Integer TYPE_STANDARD = 4;

    /**
     * 问题类型：滑动选择
     */
    public static final Integer TYPE_SLIDE = 5;

    /**
     * 问题类型：结果解读
     */
    public static final Integer TYPE_RESULT_EXPLAIN = 6;

    /**
     * 问题类型： 总分*25/题目数
     */
    public static final Integer TYPE_STANDARD_SEVEN = 7;

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 随访问卷总表 dr_survey ID
     */
    private Long surveyId;

    /**
     * 问题
     */
    private String questionName;

    /**
     * 问题类型：0单选，1多选，2填空，3自动计算得分
     */
    private Integer questionType;

    /**
     * 自动计算得分开始位置
     */
    private Integer autoScoreStart;

    /**
     * 自动计算得分结束位置
     */
    private Integer autoScoreEnd;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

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
