package com.naiterui.ehp.bs.recommend.mq.service;

import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.support.MedicationRequireMqMsg;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;

import java.util.List;

/**
 * 事件中心回调service层
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
public interface RecommendMqService {

    /**
     * 处方支付成功回调，是否处于活动中的处方
     */
    void activityPrescription(ConsultMqMsg consultMqMsg);

    /**
     * 医生接诊开始后，1h内未开处方
     */
    void doctorIssue(DoctorAssistantMqMsg workOrderMqMsg);

    /**
     * 处方30min未购，生产工单
     */
    void pendingPrescription(ConsultMqMsg consultMqMsg);

    /**
     * 处方生成23小时未购，向患者推送公众号消息-处方即将过期提醒
     */
    void recom23hNoBuyNotice(ConsultMqMsg consultMqMsg);


    /**
     * 续方申请超时未处理，自动失效
     */
    void medicationRequireExpire(MedicationRequireMqMsg medicationRequireMqMsg);

    /**
     * 判断处方状态，是否发送生成工单事件
     * @param recomStatusJudgeMqMsg
     * @return
     */
    boolean checkIsSendCreateEvent(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg);

    /**
     * 5h延迟消息，判断处方状态，是否发送生成健管工单事件
     * @param recomStatusJudgeMqMsg
     * @return
     */
    boolean checkIsSendCreateDoctorAssistantWorkOrder(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg);

    /**
     * 判断处方状态，是否发送失效工单事件
     * @param recomStatusJudgeMqMsg
     * @return
     */
    boolean checkIsSendInvalidEvent(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg);

    /**
     * 签收生成用药计划
     * @param medicationPlanMqMsg
     */
    void signForGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg);

    /**
     * 新增线下病历生成用药计划
     * @param medicationPlanMqMsg
     */
    void addOfflineCaseGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg);

    /**
     * 编辑线下病历生成用药计划
     * @param medicationPlanMqMsg
     */
    void updateOfflineCaseGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg);

    /**
     * 编辑线下病历删除处方处理用药计划
     * @param medicationPlanMqMsg
     */
    void updateOfflineCaseInvalidMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg);

    /**
     * 售后单变为完成时，用药计划改为无效
     * @param postSaleFinishInvalidMedicationMqMsg
     */
    void postSaleInvalidMedicationPlan(PostSaleFinishInvalidMedicationMqMsg postSaleFinishInvalidMedicationMqMsg);

    void sendSignForInvalidEventMqMsg(PatientMedicationSchedule schedule);

    void sendSignForInvalidEventMqMsg(String serialNumber, Long ucDoctorId, Long ucPatient);

    void addSignScheduleTheme(PatientMedicationSchedule schedule);

    /**
     * 发送复诊提醒日程
     * @param schedule
     */
    void addReminderScheduleTheme(PatientMedicationSchedule schedule);

    /**
     * @title 复诊预约优化二期
     * @description 校验是否活动中的临观处方，发送入组系统信息
     * @author liping
     * @create 2023/9/10
     * @version 1.0
     * @param[1] suggestJoinGroupMqMsg
     */
    void validateAndSendSuggestJoinGroupMsg(SuggestJoinGroupMqMsg suggestJoinGroupMqMsg);

    void checkPatientSignForMsgRead(CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg);

    void createSignForEventDelayMsg(CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg);

    void acceptSignForMsgDelayFirstCallback(String businessJSON, String msgId);

    void acceptSignForMsgDelaySecondCallback(String businessJSON, String msgId);

    void orderSignFor(OrderSignForMqMsg orderSignForMqMsg);

    void sinforMsgReadNotifyMqMsg(MsgReadNotifyMqMsg msgReadNotifyMqMsg);

    void recom1hStatusJudge(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg);

    boolean handleRecommendTrace(RecommendTraceMqMsg recommendTraceMqMsg);

    void sendDelayMsgByAdminCallback(String businessJSON, String msgId);

    void checkSignForImAndSmsRead(CheckSignForImAndSmsReadMqMsg checkSignForImAndSmsReadMqMsg);

    void delaySendSignForImMsg(DelaySendSignForImMsgMqMsg delaySendSignForImMsgMqMsg);

    void smsMsgRead(SmsMsgReadMqMsg smsMsgReadMqMsg);

    void handlePrescriptionActionEventTrace(PrescriptionActionEventTraceMqMsg actionEventTraceMqMsg);

    void dealRecomRelation(DealRecomRelationMqMsg dealRecomRelationMqMsg);

    void handleCalculationTreatmentPlanPrice(CalculatePrePriceMsg calculatePrePriceMsg);

    /**
     * 发送短信
     */
    void sendSms(String phone, Long ucDoctorId, String prescriptionSn);

    /**
     * 处方签名重试
     */
    void recomSignRetry(ConsultMqMsg consultMqMsg);

    /**
     * 用药建议发短信
     *
     * @param medicationRecommendationSmsMqMsg
     */
    void dealMedicationRecommendationSms(MedicationRecommendationSmsMqMsg medicationRecommendationSmsMqMsg);

    /**
     * 用药建议——处方签署（处方笺）
     * @param medicationRecommendationEsignMqMsg
     */
    void dealMedicationRecommendationEsign(MedicationRecommendationEsignMqMsg medicationRecommendationEsignMqMsg);

    void closeFollowup(List<PrescriptionInstanceRelation> relationList);

    /**
     * 保存虚拟推荐方
     */
    void dealVirtualCombinationPrescription(VirtualCombinationMqMsg virtualCombinationMqMsg);


    void sendMsgToPrescriptionWaitBuyAiAgent(ImMsgInfoMqMsg imMsgInfoMqMsg);

    void startPreWaitBuyAiAgentService(PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg);

    void startPreWaitBuyAiAgentTestSendSms(PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg);

    /**
     * 处理有效病历的判定和生成
     */
    void validCaseRecordGenerate(ValidCaseRecordGenerate mqMsg);

    void startPreWaitBuyAiAgentTestSendAiMag(PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg);

    void startAiAgentSaveService(AiSaveAgentServiceMqMsg aiSaveAgentServiceMqMsg);
}
