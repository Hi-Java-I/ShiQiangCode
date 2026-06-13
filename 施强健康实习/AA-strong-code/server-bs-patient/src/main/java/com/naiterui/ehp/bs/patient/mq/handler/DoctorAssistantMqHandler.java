package com.naiterui.ehp.bs.patient.mq.handler;

import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectiveScanCodeCreateMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class DoctorAssistantMqHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorAssistantMqHandler.class);

    @Value("${bs.patient.rocketmq.topic.doctor-assistant-work-order}")
    private String adWorkOrderTopic;

    @Autowired
    MqMessageHandler mqMessageHandler;

    public void patientRegisterFillHealthInfo(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        doctorAssistantMqMsg.setEventId(EventIdConstant.PATIENT_REGISTER_FILL_HEALTH_INFO);
        mqMessageHandler.sendMsg(adWorkOrderTopic, MqConstant.TAGID_WORK_ORDER_GENERATE, doctorAssistantMqMsg);
    }

    /**
     *  患者注册时，第一次绑定医生，填写健康档案工单事件
     *
     * @param ucDoctorId
     * @param doctorId
     * @param ucPatientId
     * @param patientId
     * @param doctorPatientGroupId 医患群id
     * @param assistantPatientGroupId 患者私聊群id
     * @return
     * @author lx
     * @date 2022/5/19 9:22
     */
    public void createPatientRegisterFillHealthInfoWorkOrder(Long ucDoctorId, Long doctorId, Long ucPatientId, Long patientId, String doctorPatientGroupId, String assistantPatientGroupId) {
        try {
            DoctorAssistantMqMsg doctorAssistantMqMsg = new DoctorAssistantMqMsg();
            doctorAssistantMqMsg.setUcDoctorId(ucDoctorId);
            doctorAssistantMqMsg.setUcPatientId(ucPatientId);
            doctorAssistantMqMsg.setBusinessId(String.valueOf(0));
            doctorAssistantMqMsg.setDoctorPatientGroupId(doctorPatientGroupId);
            doctorAssistantMqMsg.setAssistantPatientGroupId(assistantPatientGroupId);
            doctorAssistantMqMsg.setDoctorId(doctorId);
            doctorAssistantMqMsg.setPatientId(patientId);
            this.patientRegisterFillHealthInfo(doctorAssistantMqMsg);
        } catch (Exception e) {
            LOGGER.error("createPatientRegisterFillHealthInfoWorkOrder患者注册时，第一次绑定医生，填写健康档案工单事件异常",e);
        }
    }

}
