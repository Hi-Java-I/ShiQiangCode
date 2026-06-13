package com.naiterui.ehp.bs.doctor.vo.survey;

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
    
    @ApiModelProperty(value = "发送方式：0手动，非0-自动：发送日偏移")
    private Integer sendMethod;
    
    @ApiModelProperty(value = "随访量表说明")
    private String surveyDesc;
    
    @ApiModelProperty(value = "温馨提醒")
    private String warmReminder;
    
    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    
    @ApiModelProperty(value = "问题列表")
    private List<SurveyQuestionVO> questions;
    
    @ApiModelProperty(value = "指导建议")
    private String guidance;

    @ApiModelProperty(value = "提交状态 3-已指导  0-未指导")
    private Integer guidanceStatus;

    @ApiModelProperty(value = "复诊提醒内容")
    private String reConsultRemindContent;
    
}
