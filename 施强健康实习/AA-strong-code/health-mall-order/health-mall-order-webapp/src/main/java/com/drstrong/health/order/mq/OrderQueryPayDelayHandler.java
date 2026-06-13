package com.drstrong.health.order.mq;

import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.mq.model.event.OrderAutoCheckEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @ClassName: OrderQueryPayHandler
 * @Author:fant
 * @Description: 5min订单中心查询支付中心延时队列处理
 * @Date:Create in 20:27 2021/12/21
 * @version: v1.0
 */
@Slf4j
@Service
public class OrderQueryPayDelayHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    /**
     * 5分钟还没有回调，需要主动查询
     *
     * @param orderSn 订单编号
     */
    public void sendOrderQueryPay(String orderSn) {
        OrderAutoCheckEvent orderAutoCheckEvent = new OrderAutoCheckEvent(orderSn);
        this.sendDelayMsg(mqTopicConfig.getOrderQueryPayTopic(), mqTopicConfig.getOrderQueryPayTag(), MqDelayLevelEnum._5_MINUTE.getDelayLevel(), orderAutoCheckEvent);
    }

}
