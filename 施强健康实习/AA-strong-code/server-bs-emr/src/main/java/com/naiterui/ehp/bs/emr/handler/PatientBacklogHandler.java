package com.naiterui.ehp.bs.emr.handler;

import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.naiterui.ehp.bs.emr.config.MqTopicConfig;
import com.naiterui.ehp.bs.emr.mq.MqMessageHandler;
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
    public void sendHandlePatientBacklogDelayMq(Integer backlogType, Integer backlogOperation, Long ucOwnerId, Integer backlogStatus, String backlogTitle, String backlogContent, String businessId, String remark, Long operateUcId, int delaySeconds) {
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
        mqMessageHandler.sendDelyMsg(mqTopicConfig.getHandlePatientBacklogTopic(), null, delaySeconds, msg);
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
    public void sendCompleteOrInvalidPatientBacklogDelayMq(Integer patientBacklogType, Integer operationValue, String businessId, int delaySeconds) {
        this.sendHandlePatientBacklogDelayMq(patientBacklogType, operationValue, null, null, null, null,
                businessId, null, null, delaySeconds);
    }

    /**
     * 【完成补充诊疗记录】
     */
    public void sendCompleteSupplementaryMedicalRecordPatientBacklogMq(Integer patientBacklogType, Integer operationValue, String businessId, String remark) {
        this.sendHandlePatientBacklogMq(patientBacklogType, operationValue, null, null, null, null,
                businessId, remark, null);
    }

    /**
     * 生成【复诊预约】患者待办
     */
    public void sendCreateCureReserveBacklogMq(Long ucPatientId, Long ucDoctorId, String cureReserveId, String reserveTime) {
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue(), PatientBacklogOperationEnum.CREATE_CURE_RESERVE.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.CURE_RESERVE.getDesc(), null,
                cureReserveId, reserveTime, ucDoctorId);
    }

    /**
     * 生成【复诊提醒】患者待办
     */
    public void sendCreateCureRemindBacklogMq(Long ucPatientId, Long ucDoctorId, String cureReserveId, String reserveTime) {
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue(), PatientBacklogOperationEnum.CREATE_CURE_REMIND.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.CURE_REMIND.getDesc(), null,
                cureReserveId, reserveTime, ucDoctorId);
    }
}
