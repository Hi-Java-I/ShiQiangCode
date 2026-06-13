package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.bo.EfficacyEvaluationBO;
import com.drstrong.health.assistant.bo.EfficacyEvaluationNewBO;
import com.drstrong.health.assistant.bo.EfficacyFeedbackBO;
import com.drstrong.health.assistant.bo.SatisfactionEvaluationBO;
import com.drstrong.health.assistant.model.dto.FollowupFeedbackPlanSendDTO;
import com.drstrong.health.assistant.model.request.HelpPatientStartConsultRequest;
import com.drstrong.health.assistant.model.request.PushDoctorsCardsRequest;
import com.drstrong.health.assistant.model.request.PushEfficacyTrackingRequest;
import com.drstrong.health.assistant.model.request.RecommendDoctorSearchTraceRecordReq;
import com.drstrong.health.assistant.model.response.GuideDoctorDetailVO;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.SendFollowFeedbackCardEventMqMsg;
import com.drstrong.health.common.mq.SendNewFollowEventMqMsg;
import com.drstrong.health.common.mq.SendNewFollowUpPlanCardEventMqMsg;

import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liping
 * @since 2022/6/8
 */
public interface IHelpPatientService {

    /**
     * 帮助患者发起问诊
     *
     * @param request
     * @return
     */
    Result<Void> startConsult(HelpPatientStartConsultRequest request);

    /**
     * 推荐医生名片给患者
     *
     * @param request
     * @return
     */
    Result<Void> pushDoctorsCard(PushDoctorsCardsRequest request);

    /**
     * 推送疗效跟踪卡片消息
     *
     * @param
     * @return
     */
    Result<Void> pushEfficacyTracking(PushEfficacyTrackingRequest request);


    /**
     * 患者提交疗效评价
     *
     * @param
     * @return
     */
    Boolean patientSubmitEfficacyEvaluation(EfficacyEvaluationBO bo);

    /**
     * 患者提交满意度评价
     *
     * @param
     * @return
     */
    Boolean patientSubmitSatisfactionEvaluation(SatisfactionEvaluationBO bo);

    /**
     * 患者复诊提醒推送公众号消息
     *
     * @param localDate
     */
    void followUpReminderSendGzhMsg(LocalDate localDate, Integer reminderType) throws UnsupportedEncodingException;

    /**
     * 构造疗效跟踪卡片消息
     *
     * @param
     * @return
     */
    void sendNewFollowingCard(LocalDateTime now, List<Long> ucDoctorIds);

    /**
     * 构造疗效跟踪卡片消息
     *
     * @param
     * @return
     */
    void sendFollowingFeedbackCard(FollowupFeedbackPlanSendDTO dto);

    /**
     * 患者提交满意度评价
     *
     * @param
     * @return
     */
    Boolean patientSubmitEfficacyEvaluationNew(EfficacyEvaluationNewBO bo);

    /**
     * 推送疗效跟踪卡片消息
     *
     * @param
     * @return
     */
    void sendNewFollowUpPlanCardEvent(SendNewFollowUpPlanCardEventMqMsg message);

    /**
     * 患者提交疗效反馈结果
     *
     * @param bo
     * @return
     */
    Boolean patientSubmitFeedback(EfficacyFeedbackBO bo);

    void sendFollowFeedbackCardEvent(SendFollowFeedbackCardEventMqMsg message);

    GuideDoctorDetailVO doctorDetail(Long ucDoctorId);

    void recommendDoctorSearchTraceRecord(RecommendDoctorSearchTraceRecordReq request);

    Boolean getPopWindowsConfig();
}
