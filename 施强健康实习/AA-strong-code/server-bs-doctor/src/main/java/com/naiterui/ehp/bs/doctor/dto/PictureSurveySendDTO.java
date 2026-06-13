package com.naiterui.ehp.bs.doctor.dto;

import com.drstrong.health.common.dto.FileDTO;
import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.ehp.bs.doctor.domain.Survey;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;
import com.naiterui.ehp.bs.doctor.enums.SurveySendStateEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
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

    @ApiModelProperty("医生助手")
    private Long ucAssistantId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("推荐处方id")
    private Long recomId;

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

    /**
     * 构建量表存储对象
     */
    public SurveySend buildSurveySend(Survey survey) {
        this.setSurveyId(surveyId);

        SurveySend surveySend = new SurveySend();
        surveySend.setSurveyId(survey.getId());
        surveySend.setSurveyName(survey.getName());
        surveySend.setSurveyType(survey.getType());
        surveySend.setStatus(SurveySendStateEnum.ANSWERED.getCode());
        surveySend.setSurveyShape(YesNoEnum.YES.getValue());
        surveySend.setUcAssistantId(-1L);

        surveySend.setId(id);
        surveySend.setDoctorId(doctorId);
        surveySend.setPatientId(patientId);
        surveySend.setUcDoctorId(ucDoctorId);
        surveySend.setUcPatientId(ucPatientId);
        surveySend.setUcAssistantId(ucAssistantId);
        surveySend.setSendAt(writingAt);
        surveySend.setWritingAt(writingAt);
        surveySend.setWritingStart(writingAt);
        surveySend.setRecomId(recomId);
        surveySend.setSendPerson(sendName);
        surveySend.setAdPlanId(adPlanId);
        surveySend.setActivityFlag(activityFlag);
        surveySend.setOnLine(onLine);
        surveySend.setSurveySource(surveySource);
        surveySend.setSubmitPersonType(submitPersonType);
        surveySend.setSubmitPersonId(submitPersonId);
        surveySend.setSendPersonId(sendPersonId);
        surveySend.setSendPersonType(sendPersonType);
        return surveySend;
    }

    /**
     * 构建量表结果对象
     */
    public List<SurveySendAnswer> buildSurveySendAnswer(SurveySend surveySend) {
        List<SurveySendAnswer> surveySendAnswerList = new ArrayList<>();
        for (FileDTO fileDTO : pictureFileList) {
            int index = pictureFileList.indexOf(fileDTO);
            SurveySendAnswer surveySendAnswer = new SurveySendAnswer();
            surveySendAnswer.setSurveySendId(surveySend.getId());
            surveySendAnswer.setSurveyId(surveySend.getSurveyId());
            surveySendAnswer.setAnswerOrder(index);
            surveySendAnswer.setAnswerDetail(fileDTO.getFilePath());
            surveySendAnswer.setRemark(fileDTO.getFileName());
            Date now = new Date();
            surveySendAnswer.setCreatedAt(now);
            surveySendAnswer.setChangedAt(now);
            surveySendAnswerList.add(surveySendAnswer);
        }
        return surveySendAnswerList;
    }
}
