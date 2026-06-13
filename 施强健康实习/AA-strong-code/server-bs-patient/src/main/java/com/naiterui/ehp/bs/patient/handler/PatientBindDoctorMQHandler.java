package com.naiterui.ehp.bs.patient.handler;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.PatientBindDoctorMqMsg;
import com.naiterui.ehp.bs.patient.mq.handler.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author huangpeng
 * @description PatientBindDoctorMQHandler
 * @since 2024/12/5
 */
@Slf4j
@Component
public class PatientBindDoctorMQHandler {

    @Value("${bs.patient.rocketmq.topic.patient.bind.doctor}")
    private String patientBindDoctorTopic;

    @Value("${bs.patient.rocketmq.tag.patient.bind.doctor}")
    private String patientBindDoctorTag;

    @Resource
    private MqMessageHandler mqMessageHandler;

    public void sendPatientBindDoctorMQ(Long ucPatientId, Long ucDoctorId, Integer bindSource) {
        PatientBindDoctorMqMsg patientBindDoctorMqMsg = PatientBindDoctorMqMsg.builder()
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .bindSource(bindSource)
                .dateTimeNow(new Date())
                .build();
        mqMessageHandler.sendSelfDefineDelayMsg(patientBindDoctorTopic, patientBindDoctorTag, 3, patientBindDoctorMqMsg);
        log.info("invoke PatientBindDoctorMQHandler sendPatientBindDoctorMQ success,patientBindDoctorMqMsg:{}", JSON.toJSONString(patientBindDoctorMqMsg));
    }

}
