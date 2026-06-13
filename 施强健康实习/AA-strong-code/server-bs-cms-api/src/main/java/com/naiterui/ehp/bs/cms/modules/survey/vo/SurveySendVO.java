package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveySendAnswer;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访量表实际推送数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveySendVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "推送ID")
    private Long id;
    
    @ApiModelProperty(value = "随访量表ID")
    private Long surveyId;

    @ApiModelProperty(value = "随访计划ID")
    private Long adPlanId;

    @ApiModelProperty(value = "互联网医院 0：无  1：海南  2：桐庐")
    private Integer agencyId;

    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;

    @ApiModelProperty(value = "发起人")
    private String sendPerson;
    
    @ApiModelProperty(value = "发送方式")
    private Integer sendMethod;
    
    @ApiModelProperty(value = "发起类别")
    private String sendType;
    
    @ApiModelProperty(value = "医生ID")
    private String doctorId;
    
    @ApiModelProperty(value = "医生科室ID")
    private Integer doctorDepartmentId;
    
    @ApiModelProperty(value = "医生科室名称")
    private String doctorDepartmentName;
    
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    
    @ApiModelProperty(value = "科室名称")
    private String departmentName;
    
    @ApiModelProperty(value = "医院ID")
    private Long hospitalId;
    
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;
    
    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    
    @ApiModelProperty(value = "患者性别")
    private String patientGender;
    private Integer patientGenderValue;

    @ApiModelProperty(value = "患者城市ID")
    private Long patientCityId;
    
    @ApiModelProperty(value = "患者城市")
    private String patientCityName;
    
    @ApiModelProperty(value = "健康管家ID")
    private Long businessId;
    
    @ApiModelProperty(value = "发送时间")
    private String sendAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;
    
    @ApiModelProperty(value = "填写开始时间")
    private Date writingStart;
    
    @ApiModelProperty(value = "提交时间")
    private String writingAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date writingTime;
    
    @ApiModelProperty(value = "填写时长")
    private String writingDuration;
    
    @ApiModelProperty(value = "推送状态：0:待推送，1:已推送，2:已提交，3:已指导")
    private Integer status;
    private String statusStr;
    
    @ApiModelProperty(value = "指导建议")
    private String guidance;
    
    @ApiModelProperty(value = "指导时间")
    private String guideAt;

    @ApiModelProperty(value = "医生助手id")
    private Long ucAssistantId;

    @ApiModelProperty(value = "医生助手名字")
    private String realName;

    @ApiModelProperty(value = "是否临观量表 0否 1是")
    private Integer activityFlag;

    @ApiModelProperty(value = "量表名称")
    private String name;

    @ApiModelProperty(value = "答案列表")
    private List<SurveySendAnswer> answers;
    
}
