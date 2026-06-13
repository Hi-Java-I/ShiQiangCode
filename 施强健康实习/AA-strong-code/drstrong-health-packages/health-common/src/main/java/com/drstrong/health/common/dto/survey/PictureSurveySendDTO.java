package com.drstrong.health.common.dto.survey;

import com.drstrong.health.common.dto.FileDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * @author zws
 * 图片量表
 */
@Data
@Accessors(chain = true)
public class PictureSurveySendDTO {

    @ApiModelProperty("发送Id")
    private Long id;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("医生助手")
    private Long ucAssistantId;

    @ApiModelProperty("推荐处方id")
    private Long recomId;

    @ApiModelProperty("填写时间")
    private Date writingAt;

    @ApiModelProperty("发送人")
    private String sendName;

    @ApiModelProperty("医助随访计划id")
    private Long adPlanId;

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

    @ApiModelProperty("发送人id")
    private Long sendPersonId;
    @ApiModelProperty("发送人类型")
    private Integer sendPersonType;

    @ApiModelProperty("提交人id")
    private Long submitPersonId;
    @ApiModelProperty("提交人类型")
    private Integer submitPersonType;
}
