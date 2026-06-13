package com.drstrong.health.user.handler;

import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.drstrong.health.user.config.properties.MqProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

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
    private MqProperties mqProperties;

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
        mqMessageHandler.sendMsg(mqProperties.getHandlePatientBacklogTopic(), null, msg);
    }

    /**
     * 【通用生成患者待办方法】处理患者待办（延迟）
     */
    public void sendHandlePatientBacklogDelayMq(Integer backlogType, Integer backlogOperation, Long ucOwnerId, Integer backlogStatus, String backlogTitle, String backlogContent, String businessId, String remark, Long operateUcId, long delaySeconds) {
        log.info("发送处理患者待办延迟MQ, backlogType:{}, backlogOperation:{}, businessId:{}", backlogType, backlogOperation, businessId);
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
        mqMessageHandler.sendSelfDefineDelayMsg(mqProperties.getHandlePatientBacklogTopic(), null, delaySeconds, msg);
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
     * 生成【量表测评】患者待办
     */
    public void sendCreateScaleEvaluationBacklogMq(Long ucPatientId, String projectScaleId) {
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.SCALE_EVALUATION.getValue(), PatientBacklogOperationEnum.CREATE_SCALE_EVALUATION.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.SCALE_EVALUATION.getDesc(), null,
                projectScaleId, null, null);
    }
}
