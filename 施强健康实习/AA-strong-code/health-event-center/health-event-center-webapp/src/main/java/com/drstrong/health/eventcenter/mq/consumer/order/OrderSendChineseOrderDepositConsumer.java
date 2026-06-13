package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.order.mq.model.event.ThirdStoreOrderEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 中宝中药处方上传
 *
 * @author liuqiuyi
 * @date 2022/9/22 11:15
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "order", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.push.third.topic}", consumerGroup = "${order.push.third.consumer.group}")
@Slf4j
public class OrderSendChineseOrderDepositConsumer implements RocketMQListener<ThirdStoreOrderEvent> {

	@Autowired
	private OrderFeignClient orderFeignClient;

	@Override
	public void onMessage(ThirdStoreOrderEvent message) {
		log.info("【{}】---【order服务】---【中宝中药处方上传】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
		orderFeignClient.sendChineseOrderDepositConsumerCallBack(message);
		log.info("【{}】---【中宝中药处方上传】---消费成功", message.getMessageId());
	}
}
