package com.drstrong.health.eventcenter.mq.consumer.cure;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultCureMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 问诊正式开始后，如果医生不主动关闭，24小时后自动关闭
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.consult.24h.auto.close.topic}", consumerGroup = "${cure.consult.24h.auto.close.group}")
public class Consult24hAutoCloseConsumer implements RocketMQListener<ConsultCureMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【cure服务】---【医生不主动关闭，24小时后自动关闭】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureFeignClient.consult24hAutoClose(consultCureMqMsg);
        log.info("【{}】---【医生不主动关闭，24小时后自动关闭】---消费成功", consultCureMqMsg.getMessageId());
    }
}
