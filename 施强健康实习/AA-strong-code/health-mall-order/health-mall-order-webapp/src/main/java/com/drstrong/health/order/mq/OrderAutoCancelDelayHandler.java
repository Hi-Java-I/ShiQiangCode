package com.drstrong.health.order.mq;

import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.mq.model.event.OrderAutoCancelEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @ClassName: OrderAutoCancelHandler
 * @Author:fant
 * @Description: 1h订单自动取消处理器
 * @Date:Create in 16:52 2021/12/21
 * @version: v1.0
 */
@Slf4j
@Service
public class OrderAutoCancelDelayHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    /**
     * 发送订单自动审核消息：订单到达超时时间未支付，则系统自动取消订单
     *
     * @param combineOrderSn 虚拟父订单编号
     */
    public void sendOrderAutoCheck(String combineOrderSn) {
        OrderAutoCancelEvent orderAutoCancelEvent = new OrderAutoCancelEvent(combineOrderSn);
        this.sendDelayMsg(mqTopicConfig.getOrderAutoCancelTopic(), mqTopicConfig.getOrderAutoCancelTag(), MqDelayLevelEnum._1_HOUR.getDelayLevel(), orderAutoCancelEvent);
    }

}
