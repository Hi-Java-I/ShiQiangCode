package com.naiterui.ehp.bs.recommend.handler;

import com.drstrong.health.common.enums.PatientBacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.PatientBacklogOperationEnum;
import com.drstrong.health.common.mq.PatientBacklogMqMsg;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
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
        mqMessageHandler.sendMsg(mqTopicConfig.getRecommendHandlePatientBacklogTopic(), null, msg);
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
        mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getRecommendHandlePatientBacklogTopic(), null, delaySeconds, msg);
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
     * 发送患者待支付待办（生成 + 3天失效）
     */
    public void sendCreatePrescriptionUnpaidBacklogMq(Long ucPatientId, Long ucDoctorId, String parentInstanceSn) {
        // 发送待支付待办
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getValue(), PatientBacklogOperationEnum.CREATE_PRESCRIPTION_UNPAID.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getDesc(), null,
                parentInstanceSn, null, ucDoctorId);

        // 发送待支付待办失效延时消息
        this.sendCompleteOrInvalidPatientBacklogDelayMq(PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getValue(), PatientBacklogOperationEnum.EXPIRE_PRESCRIPTION_UNPAID.getValue(),
                parentInstanceSn, mqTopicConfig.getRecommendPatientPrescriptionUnpaidInvalidSeconds());

        // 发送完成补充诊疗记录待办
        this.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.SUPPLEMENTARY_MEDICAL_RECORD.getValue(),
                PatientBacklogOperationEnum.COMPLETE_SUPPLEMENTARY_MEDICAL_RECORD.getValue(), String.valueOf(ucDoctorId));
    }

    /**
     * 发送患者续方提醒待办（生成）
     */
    public void sendCreateXuFangRemindPatientBacklogMq(Long ucPatientId, String parentInstanceSn, String maxEndTime) {
        log.info("生成患者【续方提醒】待办，ucPatientId:{}，parentInstanceSn:{}，maxEndTime:{}", ucPatientId, parentInstanceSn, maxEndTime);
        this.sendHandlePatientBacklogMq(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue(), PatientBacklogOperationEnum.CREATE_XUFANG_REMIND.getValue(),
                ucPatientId, null, PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getDesc(), null,
                parentInstanceSn, maxEndTime, null);
    }

}
