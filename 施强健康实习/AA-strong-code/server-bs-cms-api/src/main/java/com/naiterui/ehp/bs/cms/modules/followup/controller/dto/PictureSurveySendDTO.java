package com.naiterui.ehp.bs.cms.modules.followup.controller.dto;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.dto.FileDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanDetailVO;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author zws
 * 图片量表
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class PictureSurveySendDTO {

    @ApiModelProperty("发送Id")
    private Long id;

    @ApiModelProperty("医助随访计划id")
    private Long adPlanId;

    @ApiModelProperty("子随访ID")
    private Long followUpPlanFlowId;

    @ApiModelProperty("量表id")
    private Long surveyId;

    @ApiModelProperty("量表名称")
    private String surveyName;

    @ApiModelProperty("量表图片")
    private List<String> pictureUrlList;

    @ApiModelProperty("量表图片文件")
    private List<FileDTO> pictureFileList;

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
    @ApiModelProperty("处方类型 0线上 1线下")
    private Integer onLine;
    @ApiModelProperty("量表来源 0：随访计划（不传默认） 1：导诊咨询")
    private Integer surveySource;
    @ApiModelProperty("是否临观量表 0否 1是")
    private Integer activityFlag;
    @ApiModelProperty("发送人")
    private String sendName;
    @ApiModelProperty("发送人id")
    private Long sendPersonId;
    @ApiModelProperty("发送人类型")
    private Integer sendPersonType;
    @ApiModelProperty("提交人id")
    private Long submitPersonId;
    @ApiModelProperty("提交人类型")
    private Integer submitPersonType;

    public void checkParam() {
        Ensure.that((CollUtil.isNotEmpty(this.getPictureUrlList()) || CollUtil.isNotEmpty(this.getPictureFileList()))
                && Objects.nonNull(this.getAdPlanId())).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        JwtUser user = UserUtils.getUser();
        this.setSendPersonId(user.getId())
                .setSendPersonType(5)
                .setSubmitPersonId(user.getId())
                .setSubmitPersonType(5)
                .setSendName(user.getName())
                .setWritingAt(new Date())
                .setSurveySource(0);

    }

    /**
     * 填充随访计划
     */
    public void fillByFollowUpPlanDetailVO(FollowUpPlanDetailVO followUpPlanDetailVO) {
        this.setDoctorId(followUpPlanDetailVO.getDoctorId())
                .setUcDoctorId(followUpPlanDetailVO.getUcDoctorId())
                .setPatientId(followUpPlanDetailVO.getPatientId())
                .setUcPatientId(followUpPlanDetailVO.getUcPatientId())
                .setRecomId(followUpPlanDetailVO.getPrescriptionId())
                .setActivityFlag(followUpPlanDetailVO.getActivityFlag())
                .setOnLine(followUpPlanDetailVO.getPrescriptionType());
    }
}

