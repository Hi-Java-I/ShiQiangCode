package com.drstrong.health.user.vo.survery;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author cf
 */
@Data
@Accessors(chain = true)
public class SurveyCommonVO {

    @ApiModelProperty(value = "发送Id")
    private Long id;

    @ApiModelProperty(value = "量表Id")
    private Long surveyId;

    @ApiModelProperty(value = "计划id")
    private Long planId;

    @ApiModelProperty(value = "计划名称")
    private String planName;

    @ApiModelProperty(value = "问卷名字")
    private String surveyName;

    @ApiModelProperty(value = "执行计划的第几次(按照当前最新计划的第几次计算)")
    private Integer planNumber;

    @ApiModelProperty(value = "随访计划总次数")
    private Integer planCount;

    @ApiModelProperty(value = "得分，量表结果")
    private String surveyScore;

    @ApiModelProperty(value = "发送时间")
    private Date sendAt;

    @ApiModelProperty(value = "填写时间")
    private Date writingAt;

    @ApiModelProperty(value = "指导时间")
    private Date guideAt;

    @ApiModelProperty(value = "患者名字")
    private String patientName;

    @ApiModelProperty(value = "医生名字")
    private String doctorName;

    @ApiModelProperty(value = "pc医助id")
    private Long ucAssistantId;

    @ApiModelProperty(value = "销售id")
    private Long businessId;

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "管家名字")
    private String assistantName;

    @ApiModelProperty(value = "发送人")
    private String sendName;

    @ApiModelProperty(value = "状态数字")
    private Integer patientStatus;

    @ApiModelProperty(value = "状态文本")
    private String statusString;

    @ApiModelProperty(value = "是否临观量表 0否 1是")
    private Integer activityFlag;

    @ApiModelProperty(value = "计划名称显示 0不显示 1显示")
    private Integer planNameFlag;

    @ApiModelProperty(value = "金数据链接")
    private String url;

    @ApiModelProperty("量表来源 0：随访计划（不传默认） 1：导诊咨询")
    private Integer surveySource;
}

