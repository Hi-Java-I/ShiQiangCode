package cn.strong.letao.work.task.message.consumer;

import cn.strong.letao.work.order.constants.task.MqConstant;
import cn.strong.letao.work.task.message.handler.DelayTaskHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 短信发送 消费处理
 * 
 * @author Mars
 * @date 2023/6/20 20:37
 */
@Component
@RocketMQMessageListener(topic = "${mq.prefix:}" + MqConstant.DELAY_TASK_TOPIC,
        consumerGroup = "${mq.prefix:}" + MqConstant.DELAY_TASK_GROUP)
@Slf4j
public class DelayTaskConsumer implements RocketMQListener<String> {

    @Resource
    private DelayTaskHandler delayTaskHandler;

    @Override
    public void onMessage(String message) {
        log.info("DelayTaskConsumer message={}", message);

        delayTaskHandler.doHandle(Long.valueOf(message), false);
    }
}