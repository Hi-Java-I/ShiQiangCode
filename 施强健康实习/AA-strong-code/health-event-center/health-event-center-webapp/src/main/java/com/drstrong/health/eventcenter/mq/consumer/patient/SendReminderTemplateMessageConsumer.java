package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.InvitePreOffLineMqMsg;
import com.drstrong.health.common.mq.SendReminderTemplateMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 初诊患者扫码后3h邀请患者填写预线下病历
 * @author liping
 * @since 2023/07/27
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.send-reminder-template-msg.topic}",
        consumerGroup = "${patient.send-reminder-template-msg.group}")
public class SendReminderTemplateMessageConsumer implements RocketMQListener<SendReminderTemplateMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(SendReminderTemplateMqMsg sendReminderTemplateMqMsg) {
        log.info("【{}】---【patient服务】---【复诊提醒发送模板消息】---请求体：{}", sendReminderTemplateMqMsg.getMessageId(), JSON.toJSONString(sendReminderTemplateMqMsg));
        patientFeignClient.sendReminderTemplateMsg(sendReminderTemplateMqMsg);
        log.info("【{}】---【复诊提醒发送模板消息】---消费成功", sendReminderTemplateMqMsg.getMessageId());
    }

}
