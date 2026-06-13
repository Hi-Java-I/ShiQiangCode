package com.naiterui.ehp.bs.emr.manage;

import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordInvalidMqMsg;
import com.drstrong.health.common.mq.workOrder.business.ToAddFollowupDateCreateMqMsg;
import com.drstrong.health.common.mq.workOrder.business.ToAddFollowupDateInvalidEventMqMsg;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import com.naiterui.ehp.bs.emr.mq.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 【工单】管理类
 */
@Component
@Slf4j
public class WorkOrderManage {

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Value(value = "${rocketmq.topic.work-order-event-topic}")
    private String workOrderEventTopic;

    @Value(value = "${rocketmq.tag.biz-complete-event-tag}")
    private String bizCompleteEventTag;

    @Value(value = "${rocketmq.tag.to-add-followup-date-create-event-tag}")
    private String toAddFollowupDateCreateEventTag;

    @Value(value = "${rocketmq.tag.to-add-followup-date-invalid-event-tag}")
    private String toAddFollowupDateInvalidEventTag;

    @Value(value = "${rocketmq.tag.supplement-medical-record-invalid-event-tag}")
    private String supplementMedicalRecordInvalidEventTag;

    /**
     * @title 复诊预约优化迭代
     * @description 发送MQ完成预约病历工单
     * @author liping
     * @create 2023/9/7
     * @version 1.0
     * @param[1] ucDoctorId
     * @param[2] ucPatientId
     * @param[3] completeType
     */
    public void sendReserveMedicalRrecordEventCompletedEventMqMsg(Long ucDoctorId, Long ucPatientId, Integer completeType) {
        log.info("发送MQ完成预约病历工单:{},{}", ucDoctorId, ucPatientId);
        try {
            BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
            bizCompleteWorkOrderMqMsg.setEventName(WorkOrderConstant.BIZ_COMPLETE_EVENT);
            bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(WorkOrderConstant.WORK_ORDER_TYPE_RESERVE_MEDICAL_RECORD);
            bizCompleteWorkOrderMqMsg.setWorkOrderType(WorkOrderConstant.BD_REPLY);
            bizCompleteWorkOrderMqMsg.setUcPatientId(ucPatientId);
            bizCompleteWorkOrderMqMsg.setUcDoctorId(ucDoctorId);
            bizCompleteWorkOrderMqMsg.setCompleteType(completeType);
            mqMessageHandler.sendMsg(workOrderEventTopic, bizCompleteEventTag, bizCompleteWorkOrderMqMsg);
        } catch (Exception e) {
            log.error("发送MQ完成预约病历工单失败");
        }
    }

    public void sendToAddFollowupDateCreateEventMqMsg(PatientDisease patientDisease, Integer role) {
        log.info("发送MQ生成待添加复诊日期工单:{}", patientDisease.toString());
        try {
            if (AccountTypeEnum.isDoctorAssistant(role)) {
                log.info("健管操作不生成工单");
                return;
            }
            ToAddFollowupDateCreateMqMsg msg = new ToAddFollowupDateCreateMqMsg();
            msg.setUcPatientId(patientDisease.getUcPatientId());
            msg.setPatientId(patientDisease.getPatientId());
            msg.setUcDoctorId(patientDisease.getUcDoctorId());
            msg.setDoctorId(patientDisease.getDoctorId());
            msg.setAccountType(role);
            msg.setPatientDiseaseId(patientDisease.getId());
            mqMessageHandler.sendMsg(workOrderEventTopic, toAddFollowupDateCreateEventTag, msg);
        } catch (Exception e) {
            log.error("发送MQ生成待添加复诊日期工单失败");
        }
    }


    public void sendToAddFollowupDateInvalidEventMqMsg(PatientDisease patientDisease) {
        log.info("发送MQ失效待添加复诊日期工单:{}", patientDisease.toString());
        try {
            ToAddFollowupDateInvalidEventMqMsg msg = new ToAddFollowupDateInvalidEventMqMsg();
            msg.setUcPatientId(patientDisease.getUcPatientId());
            msg.setPatientId(patientDisease.getPatientId());
            msg.setUcDoctorId(patientDisease.getUcDoctorId());
            msg.setDoctorId(patientDisease.getDoctorId());
            msg.setPatientDiseaseId(patientDisease.getId());
            msg.setReason(WorkOrderConstant.AutoCompleteReason.TO_ADD_RESERVE_FINISH);
            mqMessageHandler.sendMsg(workOrderEventTopic, toAddFollowupDateInvalidEventTag, msg);
        } catch (Exception e) {
            log.error("发送MQ失效待添加复诊日期工单");
        }
    }

    public void sendSupplementMedicalRecordInvalidEventMqMsg(PatientDisease patientDisease) {
        log.info("发送MQ失效补充诊疗记录工单:{}", patientDisease.toString());
        try {
            SupplementMedicalRecordInvalidMqMsg msg = new SupplementMedicalRecordInvalidMqMsg();
            msg.setUcPatientId(patientDisease.getUcPatientId());
            msg.setPatientId(patientDisease.getPatientId());
            msg.setUcDoctorId(patientDisease.getUcDoctorId());
            msg.setDoctorId(patientDisease.getDoctorId());
            msg.setPatientDiseaseId(patientDisease.getId());
            msg.setReason(WorkOrderConstant.AutoCompleteReason.SUPPLEMENT_SUBMIT_RECORD);
            mqMessageHandler.sendMsg(workOrderEventTopic, supplementMedicalRecordInvalidEventTag, msg);
        } catch (Exception e) {
            log.error("发送MQ失效补充诊疗记录工单");
        }
    }

}