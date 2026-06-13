package com.drstrong.health.user.vo.survery;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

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

    @ApiModelProperty(value = "提交状态 1-已提交  0-未提交")
    private Integer submitStatus;

    @ApiModelProperty(value = "指导意见")
    private String guidance;

    @ApiModelProperty(value = "提交状态 3-已指导  0-未指导")
    private Integer guidanceStatus;

    @ApiModelProperty(value = "是否显示分数")
    private Boolean showScore;
}
