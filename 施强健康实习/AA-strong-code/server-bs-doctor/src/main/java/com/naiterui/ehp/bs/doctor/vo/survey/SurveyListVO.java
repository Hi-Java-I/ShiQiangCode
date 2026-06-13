package com.naiterui.ehp.bs.doctor.vo.survey;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author cf
 */
@Data
public class SurveyListVO {

    @ApiModelProperty(value = "发送Id")
    private Long id;

    @ApiModelProperty(value = "量表Id")
    private Long surveyId;

    @ApiModelProperty(value = "问卷名字")
    private String surveyName;

    @ApiModelProperty(value = "患者名字")
    private String patientName;

    @ApiModelProperty(value = "医生名字")
    private String doctorName;

    @ApiModelProperty(value = "销售id")
    private Long businessId;

    @ApiModelProperty(value = "管家名字")
    private String assistantName;

    @ApiModelProperty(value = "发送人")
    private String sendName;

    @ApiModelProperty(value = "状态数字")
    private String status;

    @ApiModelProperty(value = "状态文本")
    private String statusString;

    @ApiModelProperty(value = "得分")
    private String surveyScore;

    @ApiModelProperty(value = "发送时间")
    private Date sendAt;

    @ApiModelProperty(value = "填写时间")
    private Date writingAt;

    @ApiModelProperty(value = "pc医助id")
    private Long ucAssistantId;

    @ApiModelProperty("量表来源 0：随访计划（不传默认） 1：导诊咨询")
    private Integer surveySource;

    @ApiModelProperty("类型 0：普通量表，1图片量表")
    private Integer surveyShape;

    @ApiModelProperty("量表图片")
    private List<String> pictureUrlList;

    @ApiModelProperty("上传人id")
    private Integer upLoadType;
    @ApiModelProperty("上传人姓名")
    private String upLoadName;

    @ApiModelProperty("提交人id")
    private Long submitPersonId;
    @ApiModelProperty("提交人类型")
    private Integer submitPersonType;
    @ApiModelProperty("提交人姓名")
    private String submitPersonName;

    /**
     * 处理数据
     */
    public void dealData(Map<Long, List<SurveySendAnswer>> surveySendAnswerListMap, Map<Long, SimpleUcUserVO> ucUserVoMap) {
        //设置发送人名字
        this.dealSendName(ucUserVoMap);

        //设置提交状态
        if (this.getWritingAt() != null) {
            this.setStatusString("已提交");
            this.setSurveyScore(this.getSurveyScore() + "分");
        } else {
            this.setStatusString("未提交");
            this.setSurveyScore("----");
        }
        //没有分值的量表置空
        if (this.getSurveyId() == 16 || this.getSurveyId() == 17 || this.getSurveyId() == 19) {
            this.setSurveyScore("----");
        }

        //图片量表
        if (YesNoEnum.isYes(surveyShape)) {
            List<SurveySendAnswer> surveySendAnswerList = Optional.ofNullable(surveySendAnswerListMap.get(id))
                    .orElse(new ArrayList<>());
            List<String> urlList = surveySendAnswerList.stream().sorted(Comparator.comparing(SurveySendAnswer::getAnswerOrder))
                    .map(SurveySendAnswer::getAnswerDetail).collect(Collectors.toList());
            this.setPictureUrlList(urlList);
        }
    }

    /**
     * 处理发送人类型
     */
    public void dealSendName(Map<Long, SimpleUcUserVO> ucUserVoMap) {
        //设置发送人名字
        if (Objects.nonNull(this.getUcAssistantId()) && this.getUcAssistantId() != 0L) {
            this.setUpLoadType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
            this.setUpLoadName(this.sendName);
            this.setSendName(CharSequenceUtil.isNotBlank(this.sendName) ? "-" + this.sendName : "");
            this.setSendName("健管" + this.sendName);
        } else if (Objects.nonNull(this.getBusinessId()) && this.getBusinessId() != 0L) {
            this.setUpLoadType(AccountTypeEnum.ASSISTANT.getValue());
            this.setUpLoadName(this.getAssistantName());
            this.setSendName("BD-" + this.getAssistantName());
        } else {
            this.setUpLoadType(AccountTypeEnum.DOCTOR.getValue());
            this.setUpLoadName(this.getDoctorName());
            this.setSendName("医生-" + this.getDoctorName());
        }

        String name = Optional.ofNullable(ucUserVoMap.get(this.submitPersonId))
                .map(x -> CharSequenceUtil.isNotBlank(x.getRealName()) ? x.getRealName() : x.getNickname())
                .orElse("");
        name = CharSequenceUtil.isNotBlank(name) ? name : String.valueOf(this.submitPersonId);
        this.setSubmitPersonName(name);
    }

}

