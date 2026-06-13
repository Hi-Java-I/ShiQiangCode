package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访量表详情数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyDetailVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "随访量表ID")
    private Long id;
    
    @ApiModelProperty(value = "随访量表名称")
    private String surveyName;
    
    @ApiModelProperty(value = "发送方式：0手动，非0-自动：发送日偏移")
    private Integer sendMethod;
    
    @ApiModelProperty(value = "随访量表说明")
    private String surveyDesc;
    
    @ApiModelProperty(value = "温馨提醒")
    private String warmReminder;
    
    @ApiModelProperty(value = "问题列表")
    private List<SurveyQuestionVO> questions;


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

}
