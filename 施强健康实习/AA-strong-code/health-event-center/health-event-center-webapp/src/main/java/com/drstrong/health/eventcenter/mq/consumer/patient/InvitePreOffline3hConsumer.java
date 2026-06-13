package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.InvitePreOffLineMqMsg;
import com.drstrong.health.common.mq.WeChatMqMsg;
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
@RocketMQMessageListener(topic = "${patient.invite-pre-offline-3h.topic}",
        selectorExpression = "${patient.invite-pre-offline-3h.tag}",
        consumerGroup = "${patient.invite-pre-offline-3h.group}")
public class InvitePreOffline3hConsumer implements RocketMQListener<InvitePreOffLineMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(InvitePreOffLineMqMsg invitePreOffLineMqMsg) {
        log.info("【{}】---【patient服务】---【初诊患者扫码后3h邀请患者填写预线下病历】---请求体：{}", invitePreOffLineMqMsg.getMessageId(), JSON.toJSONString(invitePreOffLineMqMsg));
        patientFeignClient.invitePreOffLineMsg(invitePreOffLineMqMsg);
        log.info("【{}】---【初诊患者扫码后3h邀请患者填写预线下病历】---消费成功", invitePreOffLineMqMsg.getMessageId());
    }

}
