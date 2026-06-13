package com.naiterui.ehp.bs.patient.mq.handler;

import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.naiterui.ehp.bs.patient.config.MqTopicConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
@Slf4j
public class PatientProfileSynHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value(value = "${patient.profile.syn.delaySeconds:6}")
    private Integer profileDelaySeconds;

    public void delaySyncPatientProfile(Long ucPatientId) {
        try {
            // 处理本人就诊人信息同步 发送mq 消息
            PatientProfileSaveOrUpdateMqMsg msg = new PatientProfileSaveOrUpdateMqMsg().setUcPatientId(ucPatientId);
            log.info("延迟处理本人就诊人信息同步, delaySeconds={}, msg={}", profileDelaySeconds, msg);
            mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getPatientProfileSaveOrUpdateTopic(), null, profileDelaySeconds, msg);
        } catch (Exception e) {
            log.error("处理本人就诊人信息同步 失败", e);
        }
    }

    public void delaySyncPatientProfile(List<Long> ucPatientIds) {
        try {
            // 处理本人就诊人信息同步 发送mq 消息
            PatientProfileSaveOrUpdateMqMsg msg = new PatientProfileSaveOrUpdateMqMsg().setUcPatientIds(ucPatientIds);
            log.info("延迟处理本人就诊人信息同步, delaySeconds={}, msg={}", profileDelaySeconds, msg);
            mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getPatientProfileSaveOrUpdateTopic(), null, profileDelaySeconds, msg);
        } catch (Exception e) {
            log.error("批量处理本人就诊人信息同步 失败", e);
        }
    }


    public void syncPatientProfile(Long ucPatientId) {
        try {
            // 处理本人就诊人信息同步 发送mq 消息
            PatientProfileSaveOrUpdateMqMsg msg = new PatientProfileSaveOrUpdateMqMsg().setUcPatientId(ucPatientId);
            log.info("处理本人就诊人信息同步, msg={}", msg);
            mqMessageHandler.sendMsg(mqTopicConfig.getPatientProfileSaveOrUpdateTopic(), null, msg);
        } catch (Exception e) {
            log.error("处理本人就诊人信息同步 失败", e);
        }
    }

    public void syncPatientProfile(List<Long> ucPatientIds) {
        try {
            // 处理本人就诊人信息同步 发送mq 消息
            PatientProfileSaveOrUpdateMqMsg msg = new PatientProfileSaveOrUpdateMqMsg().setUcPatientIds(ucPatientIds);
            log.info("批量处理本人就诊人信息同步, msg={}", msg);
            mqMessageHandler.sendMsg(mqTopicConfig.getPatientProfileSaveOrUpdateTopic(), null, msg);
        } catch (Exception e) {
            log.error("批量处理本人就诊人信息同步 失败", e);
        }
    }

}
