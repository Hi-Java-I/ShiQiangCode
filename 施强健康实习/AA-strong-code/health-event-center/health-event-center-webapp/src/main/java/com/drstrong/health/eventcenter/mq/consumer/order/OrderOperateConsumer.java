package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.event.OrderOperateEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 订单操作事件消费者
 *
 * @author liuqiuyi
 * @date 2022/1/4 16:31
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.operate.topic}", consumerGroup = "${order.operate.consumer.group}")
@Slf4j
public class OrderOperateConsumer implements RocketMQListener<OrderOperateEvent> {

	@Autowired
	private OrderFeignClient orderFeignClient;

	@Override
	public void onMessage(OrderOperateEvent message) {
		log.info("【{}】---【order服务】---【订单操作事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
		orderFeignClient.orderOperate(message);
		log.info("【{}】---【订单操作事件】---消费成功", message.getMessageId());
	}
}
