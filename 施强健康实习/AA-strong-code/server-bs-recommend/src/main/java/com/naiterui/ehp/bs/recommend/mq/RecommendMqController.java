package com.naiterui.ehp.bs.recommend.mq;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.support.MedicationRequireMqMsg;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import com.naiterui.ehp.bs.recommend.service.IAdvanceMedicalRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 事件中心回调Controller
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/recommend")
public class RecommendMqController {

    @Autowired
    private RecommendMqService recommendMqService;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    /**
     * 处方支付成功回调，是否处于活动中的处方
     */
    @PostMapping(value = "/activityPrescription")
    public void activityPrescription(@RequestBody ConsultMqMsg consultMqMsg) {
        log.info("【{}】---【事件中心回调】---【处方支付成功回调，是否处于活动中的处方】---请求体：{}", consultMqMsg.getMessageId(), JSON.toJSONString(consultMqMsg));
        recommendMqService.activityPrescription(consultMqMsg);
    }

    /**
     * 医生接诊开始后，1h内未开处方
     */
    @PostMapping(value = "/doctorIssue")
    public void doctorIssue(@RequestBody DoctorAssistantMqMsg workOrderMqMsg) {
        log.info("【{}】---【事件中心回调】---【医生接诊开始后，1h内未开处方】---请求体：{}", workOrderMqMsg.getMessageId(), JSON.toJSONString(workOrderMqMsg));
        recommendMqService.doctorIssue(workOrderMqMsg);
    }

    /**
     * 处方30min未购，生产工单
     */
    @PostMapping(value = "/pendingPrescription")
    public void pendingPrescription(@RequestBody ConsultMqMsg consultMqMsg) {
        log.info("【{}】---【事件中心回调】---【处方30min未购，生产工单】---请求体：{}", consultMqMsg.getMessageId(), JSON.toJSONString(consultMqMsg));
        recommendMqService.pendingPrescription(consultMqMsg);
    }

    @PostMapping(value = "/medicationRequireExpire")
    public void medicationRequireExpire(@RequestBody MedicationRequireMqMsg medicationRequireMqMsg) {
        log.info("【{}】---【事件中心回调】---【续方申请自动过期】---请求体：{}", medicationRequireMqMsg.getMessageId(), JSON.toJSONString(medicationRequireMqMsg));
        recommendMqService.medicationRequireExpire(medicationRequireMqMsg);
    }

    /**
     * 处方生成23小时未购，向患者推送公众号消息-处方即将过期提醒
     */
    @PostMapping(value = "/recom23hNoBuyNotice")
    public void recom23hNoBuyNotice(@RequestBody ConsultMqMsg consultMqMsg) {
        log.info("【{}】---【事件中心回调】---【处方即将过期提醒】---请求体：{}", consultMqMsg.getMessageId(), JSON.toJSONString(consultMqMsg));
        recommendMqService.recom23hNoBuyNotice(consultMqMsg);
    }

    /**
     * 判断处方状态，是否发送生成BD工单事件
     */
    @PostMapping(value = "/checkIsSendCreateEvent")
    public boolean checkIsSendCreateEvent(@RequestBody RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        log.info("【{}】---【事件中心回调】---【判断处方状态，是否发送生成BD工单事件】---请求体：{}", recomStatusJudgeMqMsg.getMessageId(), JSON.toJSONString(recomStatusJudgeMqMsg));
        return recommendMqService.checkIsSendCreateEvent(recomStatusJudgeMqMsg);
    }

    /**
     * 5h延迟消息，判断处方状态，是否发送生成健管工单事件
     */
    @PostMapping(value = "/checkIsSendCreateDoctorAssistantWorkOrder")
    public boolean checkIsSendCreateDoctorAssistantWorkOrder(@RequestBody RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        log.info("【{}】---【事件中心回调】---【判断处方状态，是否发送生成健管工单事件】---请求体：{}", recomStatusJudgeMqMsg.getMessageId(), JSON.toJSONString(recomStatusJudgeMqMsg));
        return recommendMqService.checkIsSendCreateDoctorAssistantWorkOrder(recomStatusJudgeMqMsg);
    }

    /**
     * 1h延迟消息，判断处方状态，是否发送生成BD工单事件
     */
    @PostMapping(value = "/recom1hStatusJudge")
    public void recom1hStatusJudge(@RequestBody RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        log.info("【{}】---【事件中心回调】---【判断处方的购买状态】---请求体：{}", recomStatusJudgeMqMsg.getMessageId(), JSON.toJSONString(recomStatusJudgeMqMsg));
        recommendMqService.recom1hStatusJudge(recomStatusJudgeMqMsg);
    }

    /**
     * 24h延迟消息，判断处方状态，是否发送失效工单事件
     *
     * @param recomStatusJudgeMqMsg
     * @return
     */
    @PostMapping(value = "/checkIsSendInvalidEvent")
    public boolean checkIsSendInvalidEvent(@RequestBody RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        log.info("【{}】---【事件中心回调】---【判断处方状态，是否发送失效工单事件】---请求体：{}", recomStatusJudgeMqMsg.getMessageId(), JSON.toJSONString(recomStatusJudgeMqMsg));
        return recommendMqService.checkIsSendInvalidEvent(recomStatusJudgeMqMsg);
    }

    @PostMapping(value = "/signForGenerateMedicationPlan")
    public void signForGenerateMedicationPlan(@RequestBody MedicationPlanMqMsg medicationPlanMqMsg) {
        log.info("【{}】---【事件中心回调】---【签收生成用药计划】---请求体：{}", medicationPlanMqMsg.getMessageId(), JSON.toJSONString(medicationPlanMqMsg));
        recommendMqService.signForGenerateMedicationPlan(medicationPlanMqMsg);
    }

    @PostMapping(value = "/addOfflineCaseGenerateMedicationPlan")
    public void addOfflineCaseGenerateMedicationPlan(@RequestBody MedicationPlanMqMsg medicationPlanMqMsg) {
        log.info("【{}】---【事件中心回调】---【新增线下病历生成用药计划】---请求体：{}", medicationPlanMqMsg.getMessageId(), JSON.toJSONString(medicationPlanMqMsg));
        recommendMqService.addOfflineCaseGenerateMedicationPlan(medicationPlanMqMsg);
    }

    @PostMapping(value = "/updateOfflineCaseGenerateMedicationPlan")
    public void updateOfflineCaseGenerateMedicationPlan(@RequestBody MedicationPlanMqMsg medicationPlanMqMsg) {
        log.info("【{}】---【事件中心回调】---【编辑线下病历生成用药计划】---请求体：{}", medicationPlanMqMsg.getMessageId(), JSON.toJSONString(medicationPlanMqMsg));
        recommendMqService.updateOfflineCaseGenerateMedicationPlan(medicationPlanMqMsg);
    }

    @PostMapping(value = "/updateOfflineCaseInvalidMedicationPlan")
    public void updateOfflineCaseInvalidMedicationPlan(@RequestBody MedicationPlanMqMsg medicationPlanMqMsg) {
        log.info("【{}】---【事件中心回调】---【编辑线下病历删除处方处理用药计划】---请求体：{}", medicationPlanMqMsg.getMessageId(), JSON.toJSONString(medicationPlanMqMsg));
        recommendMqService.updateOfflineCaseInvalidMedicationPlan(medicationPlanMqMsg);
    }

    @PostMapping(value = "/postSaleInvalidMedicationPlan")
    public void postSaleInvalidMedicationPlan(@RequestBody PostSaleFinishInvalidMedicationMqMsg postSaleFinishInvalidMedicationMqMsg) {
        log.info("【{}】---【事件中心回调】---【售后单变为完成时，用药计划改为无效】---请求体：{}", postSaleFinishInvalidMedicationMqMsg.getMessageId(), JSON.toJSONString(postSaleFinishInvalidMedicationMqMsg));
        recommendMqService.postSaleInvalidMedicationPlan(postSaleFinishInvalidMedicationMqMsg);
    }

    @PostMapping(value = "/validateAndSendSuggestJoinGroupMsg")
    public void validateAndSendSuggestJoinGroupMsg(@RequestBody SuggestJoinGroupMqMsg suggestJoinGroupMqMsg) {
        log.info("【{}】---【事件中心回调】---【校验活动临观处方，发送50400系统消息】---请求体：{}", suggestJoinGroupMqMsg.getMessageId(), JSON.toJSONString(suggestJoinGroupMqMsg));
        recommendMqService.validateAndSendSuggestJoinGroupMsg(suggestJoinGroupMqMsg);
    }

    @PostMapping(value = "/orderSignFor")
    public void orderSignFor(@RequestBody OrderSignForMqMsg orderSignForMqMsg) {
        log.info("【{}】---【订单签收)】---请求体：{}", orderSignForMqMsg.getMessageId(), JSON.toJSONString(orderSignForMqMsg));
        recommendMqService.orderSignFor(orderSignForMqMsg);
    }

    @PostMapping(value = "/delaySendSignForImMsg")
    public void delaySendSignForImMsg(@RequestBody DelaySendSignForImMsgMqMsg delaySendSignForImMsgMqMsg) {
        log.info("【{}】---【发送订单签收IM消息】---请求体：{}", delaySendSignForImMsgMqMsg.getMessageId(), JSON.toJSONString(delaySendSignForImMsgMqMsg));
        recommendMqService.delaySendSignForImMsg(delaySendSignForImMsgMqMsg);
    }

    @PostMapping(value = "/smsMsgReadMqMsg")
    public void smsMsgRead(@RequestBody SmsMsgReadMqMsg smsMsgReadMqMsg) {
        log.info("【{}】---【签收短信已读】---请求体：{}", smsMsgReadMqMsg.getMessageId(), JSON.toJSONString(smsMsgReadMqMsg));
        recommendMqService.smsMsgRead(smsMsgReadMqMsg);
    }

    @PostMapping(value = "/checkSignForImAndSmsRead")
    public void checkSignForImAndSmsRead(@RequestBody CheckSignForImAndSmsReadMqMsg checkSignForImAndSmsReadMqMsg) {
        log.info("【{}】---【校验订单签收IM消息和SMS已读情况)】---请求体：{}", checkSignForImAndSmsReadMqMsg.getMessageId(), JSON.toJSONString(checkSignForImAndSmsReadMqMsg));
        recommendMqService.checkSignForImAndSmsRead(checkSignForImAndSmsReadMqMsg);
    }

    @Deprecated
    @PostMapping(value = "/checkPatientSignForMsgRead")
    public void checkPatientSignForMsgRead(@RequestBody CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg) {
        log.info("【{}】---【订单签收时判断消息是否已读(第一次)】---请求体：{}", checkPatientSignForMsgReadMqMsg.getMessageId(), JSON.toJSONString(checkPatientSignForMsgReadMqMsg));
        recommendMqService.checkPatientSignForMsgRead(checkPatientSignForMsgReadMqMsg);
    }

    @Deprecated
    @PostMapping(value = "/createSignForEventDelayMqMsg")
    public void createSignForEventDelayMsg(@RequestBody CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg) {
        log.info("【{}】---【订单签收时判断消息是否已读(第二次)】---请求体：{}", checkPatientSignForMsgReadMqMsg.getMessageId(), JSON.toJSONString(checkPatientSignForMsgReadMqMsg));
        recommendMqService.createSignForEventDelayMsg(checkPatientSignForMsgReadMqMsg);
    }

    @PostMapping(value = "/sinforMsgReadNotify")
    public void sinforMsgReadNotifyMqMsg(@RequestBody MsgReadNotifyMqMsg msgReadNotifyMqMsg) {
        log.info("【{}】---【签收消息已读】---请求体：{}", msgReadNotifyMqMsg.getMessageId(), JSON.toJSONString(msgReadNotifyMqMsg));
        recommendMqService.sinforMsgReadNotifyMqMsg(msgReadNotifyMqMsg);
    }

    @PostMapping(value = "/recommendTrace")
    public boolean recommendTraceMqMsg(@RequestBody RecommendTraceMqMsg recommendTraceMqMsg) {
        log.info("【{}】---【处方埋点事件开始】---请求体：{}", recommendTraceMqMsg.getMessageId(), JSON.toJSONString(recommendTraceMqMsg));
        boolean eventTraceResult = recommendMqService.handleRecommendTrace(recommendTraceMqMsg);
        log.info("【{}】---【处方埋点事件结束】---处理埋点结果：{} --- 请求体：{}", recommendTraceMqMsg.getMessageId(), eventTraceResult, JSON.toJSONString(recommendTraceMqMsg));
        return eventTraceResult;
    }

    @PostMapping(value = "/prescriptionActionEventTrace")
    public Result<Void> prescriptionActionEventTrace(@RequestBody PrescriptionActionEventTraceMqMsg actionEventTraceMqMsg) {
        log.info("【{}】---【开方行为埋点事件】---请求体：{}", actionEventTraceMqMsg.getMessageId(), JSON.toJSONString(actionEventTraceMqMsg));
        recommendMqService.handlePrescriptionActionEventTrace(actionEventTraceMqMsg);
        return Result.success();
    }

    @PostMapping(value = "/dealRecomRelation")
    public Result<Void> dealRecomRelation(@RequestBody DealRecomRelationMqMsg dealRecomRelationMqMsg) {
        log.info("【{}】---【recommend服务】---【开方推荐方关联父处方处理】---请求体：{}", dealRecomRelationMqMsg.getMessageId(), dealRecomRelationMqMsg);
        recommendMqService.dealRecomRelation(dealRecomRelationMqMsg);
        log.info("【{}】---【处方推荐关系处理】---消费成功", dealRecomRelationMqMsg.getMessageId());
        return Result.success();
    }

    @PostMapping(value = "/prescriptionSkuPriceCalculation")
    public Result<Void> prescriptionSkuPriceCalculation(@RequestBody CalculatePrePriceMsg calculatePrePriceMsg) {
        log.info("【{}】---【处方sku价格计算】---请求体：{}", calculatePrePriceMsg.getMessageId(), JSON.toJSONString(calculatePrePriceMsg));
        recommendMqService.handleCalculationTreatmentPlanPrice(calculatePrePriceMsg);
        return Result.success();
    }

    @PostMapping(value = "/new/recomSignRetry")
    public Result<Void> recomSignRetry(@RequestBody ConsultMqMsg consultMqMsg) {
        log.info("【{}】---【处方签名重试】---请求体：{}", consultMqMsg.getMessageId(), JSON.toJSONString(consultMqMsg));
        recommendMqService.recomSignRetry(consultMqMsg);
        return Result.success();
    }

    @PostMapping(value = "/dealMedicationRecommendationSms")
    public Result<Void> dealMedicationRecommendationSms(@RequestBody MedicationRecommendationSmsMqMsg medicationRecommendationSmsMqMsg) {
        log.info("【{}】---【用药建议发送短信并认领】---请求体：{}", medicationRecommendationSmsMqMsg.getMessageId(), JSON.toJSONString(medicationRecommendationSmsMqMsg));
        recommendMqService.dealMedicationRecommendationSms(medicationRecommendationSmsMqMsg);
        log.info("【{}】---【用药建议发送短信并认领】---消费成功", medicationRecommendationSmsMqMsg.getMessageId());
        return Result.success();
    }

    @PostMapping(value = "/dealMedicationRecommendationEsign")
    public Result<Void> dealMedicationRecommendationEsign(@RequestBody MedicationRecommendationEsignMqMsg medicationRecommendationEsignMqMsg) {
        log.info("【{}】---【用药建议签署处方文件】---请求体：{}", medicationRecommendationEsignMqMsg.getMessageId(), JSON.toJSONString(medicationRecommendationEsignMqMsg));
        recommendMqService.dealMedicationRecommendationEsign(medicationRecommendationEsignMqMsg);
        log.info("【{}】---【用药建议签署处方文件】---消费成功", medicationRecommendationEsignMqMsg.getMessageId());
        return Result.success();
    }

    @PostMapping(value = "/dealVirtualCombinationPrescription")
    public Result<Void> dealVirtualCombinationPrescription(@RequestBody VirtualCombinationMqMsg virtualCombinationMqMsg) {
        log.info("【{}】---【保存虚拟推荐方】---请求体：{}", virtualCombinationMqMsg.getMessageId(), JSON.toJSONString(virtualCombinationMqMsg));
        recommendMqService.dealVirtualCombinationPrescription(virtualCombinationMqMsg);
        log.info("【{}】---【保存虚拟推荐方】---消费成功", virtualCombinationMqMsg.getMessageId());
        return Result.success();
    }
    @PostMapping(value = "/sendMsgToPrescriptionWaitBuyAiAgent")
    public Result<Void> sendMsgToPrescriptionWaitBuyAiAgent(@RequestBody ImMsgInfoMqMsg ImMsgInfoMqMsg) {
        log.info("【{}】---【发送患者消息到Ai智能体】---请求体：{}", ImMsgInfoMqMsg.getMessageId(), JSON.toJSONString(ImMsgInfoMqMsg));
        recommendMqService.sendMsgToPrescriptionWaitBuyAiAgent(ImMsgInfoMqMsg);
        log.info("【{}】---【发送患者消息到Ai智能体】---消费成功", ImMsgInfoMqMsg.getMessageId());
        return Result.success();
    }

    @PostMapping(value = "/startPreWaitBuyAiAgentService")
    public Result<Void> startPreWaitBuyAiAgentService(@RequestBody PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg) {
        log.info("【{}】---【智能体服务开始】---请求体：{}", preWaitBuyAiAgentServiceMqMsg.getMessageId(), JSON.toJSONString(preWaitBuyAiAgentServiceMqMsg));
        recommendMqService.startPreWaitBuyAiAgentService(preWaitBuyAiAgentServiceMqMsg);
        log.info("【{}】---【智能体服务开始】---消费成功", preWaitBuyAiAgentServiceMqMsg.getMessageId());
        return Result.success();
    }

    @PostMapping(value = "/startPreWaitBuyAiAgent/testSendSms")
    public Result<Void> startPreWaitBuyAiAgentTestSendSms(@RequestBody PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg) {
        recommendMqService.startPreWaitBuyAiAgentTestSendSms(preWaitBuyAiAgentServiceMqMsg);
        return Result.success();
    }

    @PostMapping(value = "/startPreWaitBuyAiAgent/testSendAiMag")
    public Result<Void> startPreWaitBuyAiAgentTestSendAiMsg(@RequestBody PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg) {
        recommendMqService.startPreWaitBuyAiAgentTestSendAiMag(preWaitBuyAiAgentServiceMqMsg);
        return Result.success();
    }


    @PostMapping(value = "/validCaseRecordGenerate")
    public Result<Void> validCaseRecordGenerate(@RequestBody ValidCaseRecordGenerate mqMsg) {
        log.info("【{}】---【处理有效病例判定生成】---请求体：{}", mqMsg.getMessageId(), JSON.toJSONString(mqMsg));
        recommendMqService.validCaseRecordGenerate(mqMsg);
        log.info("【{}】---【处理有效病例判定生成】---消费成功", mqMsg.getMessageId());
        return Result.success();
    }

    @PostMapping(value = "/autoAdvanceMedicalRecord")
    public Result<Void> autoAdvanceMedicalRecord(@RequestBody AutoAdvanceMedicalRecordMqMsg autoAdvanceMedicalRecordMqMsg) {
        log.info("【{}】---【处理自动审核预病历】---请求体：{}", autoAdvanceMedicalRecordMqMsg.getMessageId(), JSON.toJSONString(autoAdvanceMedicalRecordMqMsg));
        advanceMedicalRecordService.autoAdvanceMedicalRecord(autoAdvanceMedicalRecordMqMsg);
        log.info("【{}】---【处理自动审核预病历】---消费成功", autoAdvanceMedicalRecordMqMsg.getMessageId());
        return Result.success();
    }
    @PostMapping(value = "/startAiAgentSaveService")
    public Result<Void> startAiAgentSaveService(@RequestBody AiSaveAgentServiceMqMsg aiSaveAgentServiceMqMsg) {
        log.info("【{}】---【智能体保存服务开始】---请求体：{}", aiSaveAgentServiceMqMsg.getMessageId(), JSON.toJSONString(aiSaveAgentServiceMqMsg));
        recommendMqService.startAiAgentSaveService(aiSaveAgentServiceMqMsg);
        log.info("【{}】---【智能体保存服务开始】---消费成功", aiSaveAgentServiceMqMsg.getMessageId());
        return Result.success();
    }
}
