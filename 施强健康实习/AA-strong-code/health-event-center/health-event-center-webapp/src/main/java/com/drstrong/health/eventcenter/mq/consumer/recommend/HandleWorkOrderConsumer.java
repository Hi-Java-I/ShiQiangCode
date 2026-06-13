package com.drstrong.health.eventcenter.mq.consumer.recommend;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.HandleWorkOrderMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 内部处理工单
 *
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.handle-work-order-topic}", selectorExpression = "${recommend.handle-work-order-tag}",consumerGroup = "${recommend.handle.work.order.group}")
public class HandleWorkOrderConsumer implements RocketMQListener<HandleWorkOrderMqMsg> {

    @Autowired
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(HandleWorkOrderMqMsg handleWorkOrderMqMsg) {
        log.info("【{}】---【recommend服务】---【处理工单】---请求体：{}", handleWorkOrderMqMsg.getMessageId(), JSON.toJSONString(handleWorkOrderMqMsg));
        doctorAssistantFeignClient.innerHandleWorkOrder(handleWorkOrderMqMsg);
        log.info("【{}】---【医助服务处理工单回调发送】---消费成功", handleWorkOrderMqMsg.getMessageId());
    }
}
