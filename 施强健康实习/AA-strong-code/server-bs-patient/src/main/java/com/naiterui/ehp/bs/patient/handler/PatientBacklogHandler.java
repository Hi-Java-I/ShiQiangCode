package com.naiterui.ehp.bs.patient.handler;

import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.naiterui.ehp.bs.patient.config.MqTopicConfig;
import com.naiterui.ehp.bs.patient.mq.handler.MqMessageHandler;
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
    private MqTopicConfig mqTopicConfig;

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
        mqMessageHandler.sendMsg(mqTopicConfig.getHandlePatientBacklogTopic(), null, msg);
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
        mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getHandlePatientBacklogTopic(), null, delaySeconds, msg);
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
     * 【补充诊疗记录】发送患者待办延迟MQ（完成 or 失效）
     */
    public void sendCompleteOrInvalidSupplementaryMedicalRecordPatientBacklogDelayMq(Integer patientBacklogType, Integer operationValue, Long ucOwnerId, String businessId, long delaySeconds) {
        this.sendHandlePatientBacklogDelayMq(patientBacklogType, operationValue, ucOwnerId, null, null, null,
                businessId, null, null, delaySeconds);
    }

    /**
     * 发送患者【补充诊疗记录】待办（生成 + 7天失效）
     */
    public void sendCreateSupplementaryMedicalRecordBacklogMq(Long ucPatientId, Long ucDoctorId) {
        // 生成【补充诊疗记录】待办
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue(), PatientBacklogOperationEnum.CREATE_SUPPLEMENTARY_MEDICAL_RECORD.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getDesc(), mqTopicConfig.getPatientSupplementaryMedicalRecordBacklogContent(),
                String.valueOf(ucDoctorId), null, null);

        // 失效【补充诊疗记录】待办延时消息
        this.sendCompleteOrInvalidSupplementaryMedicalRecordPatientBacklogDelayMq(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue(), PatientBacklogOperationEnum.EXPIRE_SUPPLEMENTARY_MEDICAL_RECORD.getValue(),
                ucPatientId, String.valueOf(ucDoctorId), mqTopicConfig.getPatientSupplementaryMedicalRecordBacklogInvalidDelaySeconds());
    }

    /**
     * 发送患者【实名认证】待办（生成）
     */
    public void sendCreateRealNameAuthenticationBacklogMq(Long ucPatientId) {
        // 生成【实名认证】待办
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.REAL_NAME_AUTHENTICATION.getValue(), PatientBacklogOperationEnum.CREATE_REAL_NAME_AUTHENTICATION.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.REAL_NAME_AUTHENTICATION.getDesc(), mqTopicConfig.getPatientRealNameAuthenticationBacklogContent(),
                String.valueOf(ucPatientId), null, null);
    }
}
