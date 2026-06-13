package com.drstrong.health.eventcenter.feign.recommend;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.support.MedicationRequireMqMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@FeignClient(name = ServiceNameConstants.RECOMMEND, url = "${feign.url.recommend}")
public interface RecommendFeignClient {

    @PostMapping(value = "/inner/mq/recommend/activityPrescription")
    void activityPrescription(@RequestBody ConsultMqMsg consultMqMsg);

    @PostMapping(value = "/inner/mq/recommend/doctorIssue")
    void doctorIssue(@RequestBody DoctorAssistantMqMsg workOrderMqMsg);

    @PostMapping(value = "/inner/mq/recommend/pendingPrescription")
    void pendingPrescription(@RequestBody ConsultMqMsg consultMqMsg);

    @PostMapping(value = "/inner/mq/recommend/recom23hNoBuyNotice")
    void recom23hNoBuyNotice(@RequestBody ConsultMqMsg consultMqMsg);

    @PostMapping(value = "/inner/mq/recommend/medicationRequireExpire")
    void medicationRequireExpire(@RequestBody MedicationRequireMqMsg medicationRequireMqMsg);

    @PostMapping(value = "/inner/mq/recommend/checkIsSendCreateEvent")
    boolean checkIsSendCreateEvent(@RequestBody RecomStatusJudgeMqMsg recomStatusJudgeMqMsg);

    @PostMapping(value = "/inner/mq/recommend/checkIsSendCreateDoctorAssistantWorkOrder")
    boolean checkIsSendCreateDoctorAssistantWorkOrder(@RequestBody RecomStatusJudgeMqMsg recomStatusJudgeMqMsg);

    @PostMapping(value = "/inner/mq/recommend/checkIsSendInvalidEvent")
    boolean checkIsSendInvalidEvent(@RequestBody RecomStatusJudgeMqMsg recomStatusJudgeMqMsg);

    @PostMapping(value = "/inner/mq/recommend/signForGenerateMedicationPlan")
    void signForGenerateMedicationPlan(@RequestBody MedicationPlanMqMsg medicationPlanMqMsg);

    @PostMapping(value = "/inner/mq/recommend/addOfflineCaseGenerateMedicationPlan")
    void addOfflineCaseGenerateMedicationPlan(@RequestBody MedicationPlanMqMsg medicationPlanMqMsg);

    @PostMapping(value = "/inner/mq/recommend/updateOfflineCaseGenerateMedicationPlan")
    void updateOfflineCaseGenerateMedicationPlan(@RequestBody MedicationPlanMqMsg medicationPlanMqMsg);

    @PostMapping(value = "/inner/mq/recommend/updateOfflineCaseInvalidMedicationPlan")
    void updateOfflineCaseInvalidMedicationPlan(@RequestBody MedicationPlanMqMsg medicationPlanMqMsg);

    @PostMapping(value = "/inner/mq/recommend/postSaleInvalidMedicationPlan")
    void postSaleInvalidMedicationPlan(@RequestBody PostSaleFinishInvalidMedicationMqMsg postSaleFinishInvalidMedicationMqMsg);

    @PostMapping(value = "/inner/mq/recommend/validateAndSendSuggestJoinGroupMsg")
    void validateAndSendSuggestJoinGroupMsg(@RequestBody SuggestJoinGroupMqMsg suggestJoinGroupMqMsg);

    @PostMapping(value = "/inner/mq/recommend/orderSignFor")
    void orderSignFor(@RequestBody OrderSignForMqMsg orderSignForMqMsg);

    @PostMapping(value = "/inner/mq/recommend/checkPatientSignForMsgRead")
    void checkPatientSignForMsgRead(@RequestBody CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg);

    @PostMapping(value = "/inner/mq/recommend/createSignForEventDelayMqMsg")
    void createSignForEventDelayMsg(@RequestBody CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg);

    @PostMapping(value = "/inner/mq/recommend/sinforMsgReadNotify")
    void sinforMsgReadNotifyMqMsg(@RequestBody MsgReadNotifyMqMsg msgReadNotifyMqMsg);

    @PostMapping(value = "/inner/mq/recommend/recom1hStatusJudge")
    void recom1hStatusJudge(@RequestBody RecomStatusJudgeMqMsg recomStatusJudgeMqMsg);

    @PostMapping(value = "/inner/mq/recommend/recommendTrace")
    boolean recommendTraceMqMsg(@RequestBody RecommendTraceMqMsg recommendTraceMqMsg);

    @PostMapping(value = "/inner/mq/recommend/prescriptionActionEventTrace")
    Result<Void> prescriptionActionEventTrace(@RequestBody PrescriptionActionEventTraceMqMsg actionEventTraceMqMsg);

    @PostMapping(value = "/inner/mq/recommend/checkSignForImAndSmsRead")
    void checkSignForImAndSmsRead(@RequestBody CheckSignForImAndSmsReadMqMsg checkSignForImAndSmsReadMqMsg);

    @PostMapping(value = "/inner/mq/recommend/delaySendSignForImMsg")
    void delaySendSignForImMsg(@RequestBody DelaySendSignForImMsgMqMsg delaySendSignForImMsgMqMsg);

    @PostMapping(value = "/inner/mq/recommend/smsMsgReadMqMsg")
    void smsMsgRead(@RequestBody SmsMsgReadMqMsg smsMsgReadMqMsg);

    @PostMapping(value = "/inner/mq/recommend/dealRecomRelation")
    Result<Void> dealRecomRelation(@RequestBody DealRecomRelationMqMsg dealRecomRelationMqMsg);

    @PostMapping(value = "/inner/mq/recommend/prescriptionSkuPriceCalculation")
    void prescriptionSkuPriceCalculation(@RequestBody CalculatePrePriceMsg calculatePrePriceMsg);

    @PostMapping(value = "/inner/mq/recommend/new/recomSignRetry")
    Result<Void> newRecomSignRetry(@RequestBody RecomSignRetryMsg recomSignRetryMsg);

    @PostMapping(value = "/inner/mq/recommend/dealMedicationRecommendationSms")
    Result<Void> dealMedicationRecommendationSms(@RequestBody MedicationRecommendationSmsMqMsg medicationRecommendationSmsMqMsg);

    @PostMapping(value = "/inner/mq/recommend/dealMedicationRecommendationEsign")
    Result<Void> dealMedicationRecommendationEsign(@RequestBody MedicationRecommendationEsignMqMsg medicationRecommendationEsignMqMsg);

    @PostMapping(value = "/inner/mq/recommend/dealVirtualCombinationPrescription")
    Result<Void> dealVirtualCombinationPrescription(@RequestBody VirtualCombinationMqMsg virtualCombinationMqMsg);

    @PostMapping(value = "/inner/mq/recommend/sendMsgToPrescriptionWaitBuyAiAgent")
    Result<Void> sendMsgToPrescriptionWaitBuyAiAgent(@RequestBody ImMsgInfoMqMsg imMsgInfoMqMsg);

    @PostMapping(value = "/inner/mq/recommend/startPreWaitBuyAiAgentService")
    Result<Void> startPreWaitBuyAiAgentService(@RequestBody PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg);

    @PostMapping(value = "/inner/mq/recommend/validCaseRecordGenerate")
    Result<Void> validCaseRecordGenerate(ValidCaseRecordGenerate mqMsg);

    @PostMapping(value = "/inner/mq/recommend/startAiAgentSaveService")
    Result<Void> startAiAgentSaveService(AiSaveAgentServiceMqMsg aiSaveAgentServiceMqMsg);

    @PostMapping(value = "/inner/mq/recommend/autoAdvanceMedicalRecord")
    Result<Void> autoAdvanceMedicalRecord(@RequestBody AutoAdvanceMedicalRecordMqMsg autoAdvanceMedicalRecordMqMsg);

    @PostMapping(value = "/inner/mq/recommend/sendMsgAiAgentMessageReach")
    Result<Void> sendMsgAiAgentMessageReach(@RequestBody ImMsgInfoMqMsg imMsgInfoMqMsg);
}
