package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultRemindEventMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 医生拒诊，设置提醒事件
 * 适配蓝绿发布，超时未接诊mq使用新的topic
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/30
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.remind.event.new.topic}", consumerGroup = "${cure.remind.event.new.group}")
public class RemindEventNewConsumer implements RocketMQListener<ConsultRemindEventMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(ConsultRemindEventMqMsg msg) {
        log.info("【{}】---【cure服务】---【医生拒诊，设置提醒事件new】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureFeignClient.remindEventNew(msg);
        log.info("【{}】---【医生拒诊，设置提醒事件new】---消费成功", msg.getMessageId());
    }
}
