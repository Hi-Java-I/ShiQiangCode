package com.drstrong.health.order.mq.consumer;

import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.postsale.mq.model.AllReceivedNotifyOrderMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author lsx
 * @projectName health-mall-order
 * @desc 售后订单退货消息监听 全部退货的状态维护
 * @createTime 2021/12/31 17:31
 * @since TODO
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "rocketMq", name = "enable", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.all.received.topic}",consumerGroup = "${order.all.received.consumer.group}")
public class OrderRefundGoodsCallBackConsumer implements RocketMQListener<AllReceivedNotifyOrderMqEvent> {
    @Resource
    private IOrderService orderService;

    @Override
    public void onMessage(AllReceivedNotifyOrderMqEvent message) {

        log.info("start consume orderRefundCallBackConsumer:[{}]", message);
        if (null == message) {
            log.error("autoCheckEvent:endPostsaleNotifyMqEvent is null");
            return;
        }
        String orderSn = message.getOrderSn();
        if (StringUtils.isBlank(orderSn)) {
            log.error("orderSn is blank,orderSn:{}", orderSn);
            return;
        }
        orderService.refundGoodsCallBack(orderSn, message.getOperateType(), message.getUserId(), message.getReturnedStatus(), message.getAllReturnedFlag());
    }
}
