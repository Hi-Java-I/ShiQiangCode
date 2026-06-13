package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 患者的随访量表推送记录数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PatientSurveySendVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "随访量表推送记录ID")
    private Long id;
    
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    
    @ApiModelProperty(value = "计划名称")
    private String planName;
    
    @ApiModelProperty(value = "计划发送类型：1-随访计划，2-随访问卷，3-新的随访问卷")
    private Integer planSendType;
    
    @ApiModelProperty(value = "执行次数")
    private String sendCount;
    
    @ApiModelProperty(value = "随访量表名称")
    private String surveyName;
    
    @ApiModelProperty(value = "随访量表链接地址")
    private String surveyUrl;
    
    @ApiModelProperty(value = "随访量表结果")
    private String surveyResult;
    
    @ApiModelProperty(value = "发送时间")
    private String sendAt;
    
    @ApiModelProperty(value = "填写时间/提交时间")
    private String writingAt;
    
    @ApiModelProperty(value = "推送状态: 0-待推送，1-已推送，2-已提交，3-已指导")
    private Integer status;

    @ApiModelProperty(value = "是否临观量表  0否 1是")
    private Integer activityFlag;

    @ApiModelProperty(value = "医助随访计划Id")
    private Long adPlanId;
    
}
