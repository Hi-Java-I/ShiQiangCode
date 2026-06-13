package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访量表问题详情数据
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
    
    @ApiModelProperty(value = "随访量表说明")
    private String surveyDesc;
    
    @ApiModelProperty(value = "温馨提醒")
    private String warmReminder;
    
    @ApiModelProperty(value = "发送方式：0手动，非0-自动：发送日偏移")
    private Integer sendMethod;
    
    @ApiModelProperty(value = "问题列表")
    private List<SurveyQuestionVO> questions;
    
}
