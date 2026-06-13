package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.wechat.WechatTextMessage;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 18:28
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.mq.message.improveInformationDelay.topic}" ,consumerGroup = "${patient.mq.message.improveInformationDelay.group}")
public class ImproveInformationDelayMessageConsumer implements RocketMQListener<WechatTextMessage> {

    @Autowired
    private PatientFeignClient patientFeignClient;
    @Override
    public void onMessage(WechatTextMessage wechatTextMessage) {
        log.info("【{}】---【patient服务】---【患者完善个人信息】---请求体：{}", wechatTextMessage.getMessageId(), JSON.toJSONString(wechatTextMessage));
        patientFeignClient.dealImproveInformationMsg(wechatTextMessage);
        log.info("【{}】---【患者第二天10点建档校验消息回调】---消费成功", wechatTextMessage.getMessageId());
    }
}
