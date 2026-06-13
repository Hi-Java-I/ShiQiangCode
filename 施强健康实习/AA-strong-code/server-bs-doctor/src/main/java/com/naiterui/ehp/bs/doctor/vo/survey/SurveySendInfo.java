package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访量表推送记录数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveySendInfo implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "随访量表推送记录ID")
    private Long id;
    
    @ApiModelProperty(value = "推送状态: 0-待推送，1-已推送，2-已提交，3-已指导")
    private Integer status;
    
    @ApiModelProperty(value = "随访量表名称")
    private String surveyName;
    
    @ApiModelProperty(value = "随访量表链接地址")
    private String surveyUrl;
    
    @ApiModelProperty(value = "随访量表总分")
    private Integer surveyScore;
    
    @ApiModelProperty(value = "发送时间")
    private String sendAt;
    
    @ApiModelProperty(value = "填写时间/提交时间")
    private String writingAt;
    
    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    
    @ApiModelProperty(value = "患者性别")
    private String patientGender;
    
    @ApiModelProperty(value = "患者年龄")
    private String patientAge;
    
}
