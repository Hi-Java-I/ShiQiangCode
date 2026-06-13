package com.drstrong.health.eventcenter.mq.consumer.payment;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.payment.PaymentFeignClient;
import com.drstrong.health.payment.mq.model.RefundQueryMqMsg;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 查询退款结果消费者
 *
 * @author liuqiuyi
 * @date 2023/2/22 14:35
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "payment", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${payment.refund.query.topic}", consumerGroup = "${payment.refund.query.group}")
public class PayRefundConsumer implements RocketMQListener<RefundQueryMqMsg> {

	@Autowired
	private PaymentFeignClient paymentFeignClient;

	@Override
	public void onMessage(RefundQueryMqMsg refundQueryMqMsg) {
		log.info("【{}】---【payment服务】---【查询退款结果发送mq数据】---请求体：{}", refundQueryMqMsg.getMessageId(), JSON.toJSONString(refundQueryMqMsg));
		paymentFeignClient.refundQuery(refundQueryMqMsg);
		log.info("【{}】---【payment服务】---【查询退款结果发送mq数据】---消费成功", refundQueryMqMsg.getMessageId());
	}
}
