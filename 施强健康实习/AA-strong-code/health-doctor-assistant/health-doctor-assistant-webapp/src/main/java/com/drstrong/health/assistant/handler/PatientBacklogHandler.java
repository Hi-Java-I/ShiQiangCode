package com.drstrong.health.assistant.handler;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.assistant.config.MqConfig;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/8/13 9:54
 * @ClassName: PatientBacklogHandler
 * @Description : 患者待办处理器
 */
@Service
@Slf4j
public class PatientBacklogHandler {

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqConfig mqConfig;

    /**
     * 【通用生成患者待办方法】处理患者待办（及时）
     */
    public void sendHandlePatientBacklogMq(Integer backlogType, Integer backlogOperation, Long ucOwnerId, Integer backlogStatus, String backlogTitle, String backlogContent, String businessId, String remark, Long operateUcId) {
        log.info("发送处理患者待办MQ, backlogType:{}, backlogOperation:{}, businessId:{}", backlogType, backlogOperation, businessId);
        PatientBacklogMqMsg msg = PatientBacklogMqMsg.builder()
                .backlogType(backlogType)
                .backlogOperation(backlogOperation)
                .ucOwnerId(ucOwnerId)
                .backlogStatus(backlogStatus)
                .backlogTitle(backlogTitle)
                .backlogContent(backlogContent)
                .businessId(businessId)
                .remark(remark)
                .operateUcId(operateUcId)
                .build();
        // 发送处理患者待办MQ
        mqMessageHandler.sendMsg(mqConfig.getHandledPatientBacklogTopic(), null, msg);
    }

    /**
     * 【通用生成患者待办方法】处理患者待办（延迟）
     */
    public void sendHandlePatientBacklogDelayMq(Integer backlogType, Integer backlogOperation, Long ucOwnerId, Integer backlogStatus, String backlogTitle, String backlogContent, String businessId, String remark, Long operateUcId, long delaySeconds) {
        log.info("发送处理患者待办延迟MQ, backlogType:{}, backlogOperation:{}, businessId:{}, delaySeconds:{}", backlogType, backlogOperation, businessId, delaySeconds);
        PatientBacklogMqMsg msg = PatientBacklogMqMsg.builder()
                .backlogType(backlogType)
                .backlogOperation(backlogOperation)
                .ucOwnerId(ucOwnerId)
                .backlogStatus(backlogStatus)
                .backlogTitle(backlogTitle)
                .backlogContent(backlogContent)
                .businessId(businessId)
                .remark(remark)
                .operateUcId(operateUcId)
                .build();
        // 发送处理患者待办延迟MQ
        mqMessageHandler.sendSelfDefineDelayMsg(mqConfig.getHandledPatientBacklogTopic(), null, delaySeconds, msg);
    }

    /**
     * 【通用完成/失效患者待办方法】发送患者待办（完成 or 失效）
     */
    public void sendCompleteOrInvalidPatientBacklogMq(Integer patientBacklogType, Integer operationValue, String businessId) {
        this.sendHandlePatientBacklogMq(patientBacklogType, operationValue, null, null, null, null,
                businessId, null, null);
    }

    /**
     * 【通用完成/失效患者待办方法】发送患者待办延迟MQ（完成 or 失效）
     */
    public void sendCompleteOrInvalidPatientBacklogDelayMq(Integer patientBacklogType, Integer operationValue, String businessId, long delaySeconds) {
        this.sendHandlePatientBacklogDelayMq(patientBacklogType, operationValue, null, null, null, null,
                businessId, null, null, delaySeconds);
    }

    /**
     * 发送患者【诊疗跟踪】待办（生成 + 下一次发送时间失效）
     */
    public void sendCreateEfficacyFollowupBacklogMq(Long ucPatientId, String followUpPlanCardId, Date invalidEndTime) {
        // 生成【诊疗跟踪】待办
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue(), PatientBacklogOperationEnum.CREATE_EFFICACY_FOLLOWUP.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getDesc(), null,
                followUpPlanCardId, null, null);

        // 失效【诊疗跟踪】待办延时消息
        // 计算失效时间
        long invalidSeconds;
        if (ObjectUtil.isNotNull(invalidEndTime)) {
            long betweenSeconds = DateUtil.between(new Date(), invalidEndTime, DateUnit.SECOND);
            invalidSeconds = betweenSeconds > 0 ? betweenSeconds : 0;
            log.info("计算延迟时间: 延迟秒数={}", invalidSeconds);
        } else {
            // 使用默认延迟（兜底）
            invalidSeconds = mqConfig.getPatientEfficacyFollowupBacklogInvalidDelaySeconds();
            log.info("使用默认延迟时间: {}秒", invalidSeconds);
        }
        this.sendCompleteOrInvalidPatientBacklogDelayMq(PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue(), PatientBacklogOperationEnum.EXPIRE_EFFICACY_FOLLOWUP.getValue(),
                followUpPlanCardId, invalidSeconds);
    }

    /**
     * 发送患者【诊疗反馈】待办（生成 + 当天失效）
     */
    public void sendCreateEfficacyFeedbackBacklogMq(Long ucPatientId, String followUpPlanCardId) {
        // 生成【诊疗反馈】待办
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getValue(), PatientBacklogOperationEnum.CREATE_EFFICACY_FEEDBACK.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getDesc(), null,
                followUpPlanCardId, null, null);

        // 失效【诊疗反馈】待办延时消息 （获取当天结束时间并计算秒数差）
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        long secondsUntilEndOfDay = LocalDateTimeUtil.between(LocalDateTime.now(), endOfDay).getSeconds();
        if (ObjectUtil.isNotNull(secondsUntilEndOfDay)) {
            // 兜底
            secondsUntilEndOfDay = mqConfig.getPatientEfficacyFeedbackBacklogInvalidDelaySeconds();
        }
        this.sendCompleteOrInvalidPatientBacklogDelayMq(PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getValue(), PatientBacklogOperationEnum.EXPIRE_EFFICACY_FEEDBACK.getValue(),
                followUpPlanCardId, secondsUntilEndOfDay);
    }
}
