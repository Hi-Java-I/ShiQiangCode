package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultRemindMqMsg;
import com.drstrong.health.common.mq.LeTaoTaskRemoteMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 提醒延时消息
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.letao.date.reserve.topic}", consumerGroup = "${cure.letao.date.reserve.group}")
public class LeTaoTaskMsgConsumer implements RocketMQListener<LeTaoTaskRemoteMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(LeTaoTaskRemoteMqMsg msg) {
        log.info("【{}】---【cure服务】---【乐桃日程创建】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureFeignClient.sendLeTaoTaskRemote(msg);
        log.info("【{}】---【乐桃日程创建】---消费成功", msg.getMessageId());
    }
}
