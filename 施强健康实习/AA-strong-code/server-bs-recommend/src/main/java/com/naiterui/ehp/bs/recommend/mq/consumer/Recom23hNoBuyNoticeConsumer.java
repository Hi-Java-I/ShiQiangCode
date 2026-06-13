package com.naiterui.ehp.bs.recommend.mq.consumer;


import com.drstrong.health.common.mq.ConsultMqMsg;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 处方生成23小时未购，向患者推送公众号消息-处方即将过期提醒
 * @author zhangzhenwu
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${bs.recommend.rocketmq.topic.prescription-23h-no-buy-delay-msg}",
        consumerGroup = "${bs.recommend.rocketmq.consumer-group.prescription-23h-no-buy}")
@Slf4j
public class Recom23hNoBuyNoticeConsumer implements RocketMQListener<ConsultMqMsg> {

    @Autowired
    private RecommendMqService recommendMqService;

    @Override
    public void onMessage(ConsultMqMsg consultMqMsg) {
        recommendMqService.recom23hNoBuyNotice(consultMqMsg);
    }
}
