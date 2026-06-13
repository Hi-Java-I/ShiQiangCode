package com.naiterui.ehp.bs.cms.modules.followup.controller.dto;

import com.drstrong.health.common.dto.FileDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zws
 * 图片量表
 */
@Data
@Accessors(chain = true)
public class PictureSurveySendNewDTO {

    @ApiModelProperty("发送Id")
    private Long id;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("医生助手")
    private Long ucAssistantId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("推荐处方id")
    private Long recomId;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("填写时间")
    private Date writingAt;

    @ApiModelProperty("发送人")
    private String sendName;

    @ApiModelProperty("医助随访计划id")
    private Long adPlanId;

    @ApiModelProperty("子随访ID")
    private Long followUpPlanFlowId;

    @ApiModelProperty("是否临观量表 0否 1是")
    private Integer activityFlag;

    @ApiModelProperty("处方类型 0线上 1线下")
    private Integer onLine;

    @ApiModelProperty("量表来源 0：随访计划（不传默认） 1：导诊咨询")
    private Integer surveySource;

    @ApiModelProperty("量表图片")
    private List<String> pictureUrlList;

    @ApiModelProperty("量表图片文件")
    private List<FileDTO> pictureFileList;

    @ApiModelProperty("量表id")
    private Long surveyId;

    @ApiModelProperty("量表名称")
    private String surveyName;

    @ApiModelProperty("发送人id")
    private Long sendPersonId;
    @ApiModelProperty("发送人类型")
    private Integer sendPersonType;

    @ApiModelProperty("提交人id")
    private Long submitPersonId;
    @ApiModelProperty("提交人类型")
    private Integer submitPersonType;

}
