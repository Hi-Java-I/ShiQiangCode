package cn.strong.letao.work.task.message.consumer;

import cn.strong.letao.work.task.message.MessageExecutor;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 消息统一消费监听器
 * @author szz
 * @date 2023/4/6 15:34
 */

@Component
@RocketMQMessageListener(topic = "${letao.task.msg.topic:letao_task_msg_topic}",
        consumerGroup = "${task.msg.consumer.group:task_msg_consumer_group}")
@Slf4j
public class MsgConsumer implements RocketMQListener<TaskEventMessage> {

    @Resource
    private MessageExecutor messageExecutor;
    @Override
    public void onMessage(TaskEventMessage message) {
        log.info("msg_consumer:"+message.toString());
        messageExecutor.execute(message);
    }
}
