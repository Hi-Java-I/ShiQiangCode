package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访量表推送详情数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveySendDetailVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "随访量表推送记录ID")
    private Long id;
    
    @ApiModelProperty(value = "推送状态: 0-待推送，1-已推送，2-已提交，3-已指导")
    private Integer status;
    
    @ApiModelProperty(value = "随访量表名称")
    private String surveyName;
    
    @ApiModelProperty(value = "随访量表说明")
    private String surveyDesc;
    
    @ApiModelProperty(value = "温馨提醒")
    private String warmReminder;
    
    @ApiModelProperty(value = "问题列表")
    private List<SurveyQuestionVO> questions;
    
    @ApiModelProperty(value = "指导建议")
    private String guidance;
    
}
