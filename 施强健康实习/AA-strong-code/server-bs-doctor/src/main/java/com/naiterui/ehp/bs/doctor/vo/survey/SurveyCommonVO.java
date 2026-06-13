package com.naiterui.ehp.bs.doctor.vo.survey;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.dto.FileDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.FileUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.enums.ActivityScaleStatusEnum;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;
import com.naiterui.ehp.bs.doctor.enums.EmptySurveyEnum;
import com.naiterui.ehp.bs.doctor.enums.SurveyStateEnum;
import com.naiterui.ehp.bs.doctor.utils.SurveyUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.*;
import java.util.stream.Collectors;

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

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;


    /**
     *  就诊人ID
     */
    private Long patientProfileId;


    /**
     *  就诊人详情
     */
    private PatientProfileCommonVO patientProfileCommonVO;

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

    @ApiModelProperty("类型 0：普通量表，1图片量表")
    private Integer surveyShape;

    @ApiModelProperty("量表图片")
    private List<String> pictureUrlList;

    @ApiModelProperty("量表图片文件")
    private List<FileDTO> pictureFileList;

    @ApiModelProperty("发送人id")
    private Long sendPersonId;
    @ApiModelProperty("发送人类型")
    private Integer sendPersonType;
    @ApiModelProperty("发送人姓名")
    private String sendPersonName;

    @ApiModelProperty("提交人id")
    private Long submitPersonId;
    @ApiModelProperty("提交人类型")
    private Integer submitPersonType;
    @ApiModelProperty("提交人姓名")
    private String submitPersonName;

    /**
     * @see ScaleCenterTypeEnum
     */
//    @ApiModelProperty(value = "量表类型 0-老量表 1-新量表（动态表单）")
    @ApiModelProperty(value = "量表类型 1-老随访量表 2-新健康量表中心 3-项目量表")
    private Integer surveyType = 0;

    /**
     * surveyType = 2 才需要用到，用于填写部分
     */
    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    @ApiModelProperty("排序时间")
    private Date sortTime;

    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    /**
     * 处理值
     */
    public void dealField(Map<Long, Long> planIdCountMap, Map<Long, SimpleUcUserVO> ucUserVoMap, Map<Long, List<SurveySendAnswer>> surveySendAnswerListMap) {
        //普通量表
        this.dealField(planIdCountMap, ucUserVoMap);

        //图片量表
        if (YesNoEnum.isYes(surveyShape)) {
            this.setSendName("医助");
            this.setSurveyScore(null);

            //兼容老逻辑
            List<SurveySendAnswer> surveySendAnswerList = Optional.ofNullable(surveySendAnswerListMap.get(id))
                    .orElse(new ArrayList<>());
            List<String> urlList = surveySendAnswerList.stream().sorted(Comparator.comparing(SurveySendAnswer::getAnswerOrder))
                    .map(SurveySendAnswer::getAnswerDetail).collect(Collectors.toList());
            this.setPictureUrlList(urlList);

            List<FileDTO> fileDTOList = surveySendAnswerList.stream().sorted(Comparator.comparing(SurveySendAnswer::getAnswerOrder))
                    .map(x -> FileDTO.builder().businessId(x.getId())
                            .fileName(CharSequenceUtil.isNotBlank(x.getRemark()) ? x.getRemark() : FileUtil.getDefaultName(x.getAnswerDetail()))
                            .filePath(x.getAnswerDetail()).build())
                    .collect(Collectors.toList());
            this.setPictureFileList(fileDTOList);
        }
    }

    /**
     * 处理值
     */
    public void dealField(Map<Long, Long> planIdCountMap, Map<Long, SimpleUcUserVO> ucUserVoMap) {
        //设置发送人名字
        if (Objects.nonNull(this.getSendPersonId()) && Objects.equals(this.getSendPersonId(), 0L)) {
            this.setSendPersonType(AccountTypeEnum.SYSTEM.getValue());
            this.setSendPersonName("");
        } else if (Objects.nonNull(this.getSendPersonId()) && !Objects.equals(this.getSendPersonId(), 0L)) {
            String name = Optional.ofNullable(ucUserVoMap.get(this.getSendPersonId()))
                    .map(x -> CharSequenceUtil.isNotBlank(x.getRealName()) ? x.getRealName() : x.getNickname())
                    .orElse("");
            this.setSendPersonType(Objects.equals(this.sendPersonType, 0L) ? AccountTypeEnum.ASSISTANT.getValue() : this.sendPersonType);
            this.setSendPersonName(name);
        } else if (Objects.nonNull(this.getBusinessId()) && !Objects.equals(this.getBusinessId(), 0L)) {
            this.setSendPersonId(this.getBusinessId());
            this.setSendPersonType(UserUtil.getIdentityType());
            this.setSendPersonName(this.getSendName());
            this.setSendName(AccountTypeEnum.getDesAndName(UserUtil.getIdentityType(), this.getSendName()));
        } else if (Objects.nonNull(this.getUcAssistantId()) && !Objects.equals(this.getUcAssistantId(), 0L)) {
            String name = Optional.ofNullable(ucUserVoMap.get(this.getUcAssistantId()))
                    .map(x -> CharSequenceUtil.isNotBlank(x.getRealName()) ? x.getRealName() : x.getNickname())
                    .orElse("");
            this.setSendName(AccountTypeEnum.getDesAndName(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), name));
            this.setSendPersonId(this.getUcAssistantId());
            this.setSendPersonType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
            this.setSendPersonName(name);
        } else {
            String name = Optional.ofNullable(ucUserVoMap.get(this.getUcDoctorId()))
                    .map(x -> CharSequenceUtil.isNotBlank(x.getRealName()) ? x.getRealName() : x.getNickname())
                    .orElse("");
            this.setSendName(AccountTypeEnum.getDesAndName(AccountTypeEnum.DOCTOR.getValue(), name));
            this.setSendPersonId(this.getUcDoctorId());
            this.setSendPersonType(AccountTypeEnum.DOCTOR.getValue());
            this.setSendPersonName(name);
        }
        //设置提交人
        if (Objects.equals(0, this.submitPersonType)) {
            this.setSubmitPersonType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
        }
        String name = Optional.ofNullable(ucUserVoMap.get(this.getSubmitPersonId()))
                .map(x -> CharSequenceUtil.isNotBlank(x.getRealName()) ? x.getRealName() : x.getNickname())
                .orElse("");
        this.setSubmitPersonName(name);
        //患者姓名
        SimpleUcUserVO patient = ucUserVoMap.get(this.getUcPatientId());
        name = Optional.ofNullable(patient)
                .map(x -> CharSequenceUtil.isNotBlank(x.getRealName()) ? x.getRealName() : x.getNickname())
                .map(x -> CharSequenceUtil.isNotBlank(x) ? x : AccountTypeEnum.PATIENT.getDescription() + patient.getId().toString())
                .orElse("");
        this.setPatientName(name);
        //设置提交状态
        this.setStatusString(SurveyStateEnum.getDes(this.getPatientStatus()));

        //没有分值的量表置空
        if (EmptySurveyEnum.isEmptySurvey(this.getSurveyId()) || ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue().equals(this.surveyType)) {
            this.setSurveyScore(null);
        }
        //处理随访计划次数
        final Long count = planIdCountMap.get(this.getPlanId());
        this.setPlanCount(count != null ? count.intValue() : 0);
        //处理计划名称显示
        this.setPlanNameFlag(YesNoEnum.NO.getValue());
        if (Objects.nonNull(this.getPlanId()) && !YesNoEnum.NO.getValue().equals(this.planCount)) {
            this.setPlanNameFlag(YesNoEnum.YES.getValue());
        }

        //随访问卷url处理
        if (ScaleCenterTypeEnum.OLD_SURVEY.getValue().equals(surveyType) && this.getPatientStatus() >= SurveySend.STATUS_ANSWERED && !YesNoEnum.isYes(surveyShape)) {
            this.setUrl(SurveyUtils.surveySendAnsweredUrl(this.id, this.surveyId, this.url));
        }
    }
}

